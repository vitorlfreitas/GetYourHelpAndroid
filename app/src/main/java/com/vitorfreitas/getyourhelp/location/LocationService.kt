package com.vitorfreitas.getyourhelp.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.vitorfreitas.getyourhelp.data.Coordinates
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Both location permissions are requested together. The user can still choose "approximate" only. */
val LOCATION_PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

/** True if the user allowed precise or approximate location. */
fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

/**
 * The GPS sensor (fused location provider from Google Play services) and place-name lookups
 * (geocoding) in both directions. The user's own position is only kept in memory, never saved.
 */
class LocationService(private val context: Context) {
    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }
    private val osm = OsmGeocoder() // backup when Android's geocoder fails
    private val _myLocation = MutableStateFlow<Coordinates?>(null)

    /** The last position read (null until then), for the distances on screen. */
    val myLocation: StateFlow<Coordinates?> = _myLocation.asStateFlow()

    fun hasPermission(): Boolean = hasLocationPermission(context)

    /** The current position (or the last known one), or null without permission, with location off or on timeout. */
    @SuppressLint("MissingPermission") // hasPermission() is checked first
    suspend fun currentLocation(): Coordinates? {
        if (!hasPermission()) return null
        val precise = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        // A single reading, so high accuracy costs little battery
        val priority = if (precise) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val location = try {
            val cancellation = CancellationTokenSource()
            val fresh = try {
                withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
                    fusedClient.getCurrentLocation(priority, cancellation.token).await()
                }
            } finally {
                cancellation.cancel() // stops the request if it timed out
            }
            fresh ?: fusedClient.lastLocation.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the location", e)
            null
        }
        return location?.let { Coordinates(it.latitude, it.longitude) }?.also { _myLocation.value = it }
    }

    /**
     * The name of the area around [point], e.g. "Montenotte, Cork", or null if it cannot be found.
     * Tries Android's geocoder first (with retries), then OpenStreetMap.
     */
    suspend fun areaName(point: Coordinates): String? {
        val addresses = platformLookup { geocoder ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    geocoder.getFromLocation(point.latitude, point.longitude, MAX_RESULTS, addressesListener(continuation))
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(point.latitude, point.longitude, MAX_RESULTS).orEmpty()
                }
            }
        }
        // Some results have no area parts (e.g. only a road), so use the first one that gives a name
        return addresses?.firstNotNullOfOrNull { areaLabel(it.subLocality, it.locality, it.subAdminArea, it.adminArea) }
            ?: fallback("area name") { osm.areaName(point) }
    }

    /** The position of a typed place, e.g. "Rathmines, Dublin", or null if it cannot be found. */
    suspend fun coordinatesOf(place: String): Coordinates? {
        val addresses = platformLookup { geocoder ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { continuation ->
                    geocoder.getFromLocationName(place, MAX_RESULTS, addressesListener(continuation))
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(place, MAX_RESULTS).orEmpty()
                }
            }
        }
        return addresses?.firstOrNull { it.hasLatitude() && it.hasLongitude() }?.let { Coordinates(it.latitude, it.longitude) }
            ?: fallback("place search") { osm.coordinatesOf(place) }
    }

    /**
     * Android's geocoder (a Google service that needs internet). It often fails once with
     * "IOException: grpc failed" and then works, so errors and timeouts are retried a few times.
     * An empty list means it answered but found nothing. Null means it kept failing.
     */
    private suspend fun platformLookup(block: suspend (Geocoder) -> List<Address>): List<Address>? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        repeat(GEOCODER_ATTEMPTS) { attempt ->
            if (attempt > 0) delay(RETRY_DELAY_MS * attempt) // 0.5 s, then 1 s
            try {
                val addresses = withTimeoutOrNull(GEOCODER_TIMEOUT_MS) { block(geocoder) }
                if (addresses != null) return addresses
                Log.w(TAG, "Geocoder timed out (attempt ${attempt + 1} of $GEOCODER_ATTEMPTS)")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Geocoder failed (attempt ${attempt + 1} of $GEOCODER_ATTEMPTS): ${e.message}")
            }
        }
        return null
    }

    /** Runs an OpenStreetMap lookup. Any failure (e.g. no internet) just gives null. */
    private suspend fun <T> fallback(what: String, block: suspend () -> T?): T? = try {
        block().also { Log.i(TAG, "OpenStreetMap $what: ${if (it == null) "nothing found" else "found"}") }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "OpenStreetMap $what failed", e)
        null
    }

    /** Android 13+ geocoder callback: resumes with the addresses, or throws on error so it can be retried. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun addressesListener(continuation: CancellableContinuation<List<Address>>) =
        object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: MutableList<Address>) {
                if (continuation.isActive) continuation.resume(addresses)
            }

            override fun onError(errorMessage: String?) {
                if (continuation.isActive) continuation.resumeWithException(IOException(errorMessage ?: "Geocoder error"))
            }
        }

    private companion object {
        const val TAG = "LocationService"
        const val LOCATION_TIMEOUT_MS = 10_000L
        const val GEOCODER_TIMEOUT_MS = 4_000L
        const val GEOCODER_ATTEMPTS = 3
        const val RETRY_DELAY_MS = 500L
        const val MAX_RESULTS = 5
    }
}
