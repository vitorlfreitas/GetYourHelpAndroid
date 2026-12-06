package com.vitorfreitas.getyourhelp.location

import com.vitorfreitas.getyourhelp.BuildConfig
import com.vitorfreitas.getyourhelp.data.Coordinates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/**
 * Backup place lookups with OpenStreetMap's free Nominatim service, used only when
 * Android's fails. Nominatim asks apps to send a User-Agent that names them and to make
 * at most one request per second, which a single button tap respects. Errors throw, so the caller decides.
 */
class OsmGeocoder {

    /** The name of the area around [point], e.g. "Montenotte, Cork", or null if there is none. */
    suspend fun areaName(point: Coordinates, locale: Locale = Locale.getDefault()): String? {
        // Only the approximate point (about 100 m) leaves the phone, which is enough for an area name
        val near = point.approximate()
        val json = get("reverse?format=jsonv2&zoom=14&lat=${near.latitude}&lon=${near.longitude}", locale)
        val address = JSONObject(json).optJSONObject("address") ?: return null
        return areaLabel(
            subLocality = address.text("suburb") ?: address.text("neighbourhood") ?: address.text("quarter")
                ?: address.text("city_district"),
            locality = address.text("city") ?: address.text("town") ?: address.text("village"),
            subAdminArea = address.text("county"),
            adminArea = address.text("state")
        )
    }

    /** The position of a typed place, e.g. "Rathmines, Dublin", or null if it is not found. */
    suspend fun coordinatesOf(place: String, locale: Locale = Locale.getDefault()): Coordinates? {
        val json = get("search?format=jsonv2&limit=1&q=${URLEncoder.encode(place, "UTF-8")}", locale)
        val first = JSONArray(json).optJSONObject(0) ?: return null
        val latitude = first.optString("lat").toDoubleOrNull() ?: return null
        val longitude = first.optString("lon").toDoubleOrNull() ?: return null
        return Coordinates(latitude, longitude)
    }

    /** A GET request to Nominatim that returns the response body. Throws on network errors or a bad status. */
    private suspend fun get(pathAndQuery: String, locale: Locale): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/$pathAndQuery&accept-language=${locale.toLanguageTag()}")
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("User-Agent", USER_AGENT)
            val status = connection.responseCode
            check(status == HttpURLConnection.HTTP_OK) { "Nominatim answered HTTP $status" }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    /** A non-blank string field, or null. */
    private fun JSONObject.text(name: String): String? = optString(name).trim().takeIf { it.isNotEmpty() }

    private companion object {
        const val BASE_URL = "https://nominatim.openstreetmap.org"
        const val USER_AGENT = "GetYourHelp/${BuildConfig.VERSION_NAME} (Android; ${BuildConfig.APPLICATION_ID})"
        const val TIMEOUT_MS = 5_000
    }
}
