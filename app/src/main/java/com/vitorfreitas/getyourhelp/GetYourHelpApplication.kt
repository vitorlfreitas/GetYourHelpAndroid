package com.vitorfreitas.getyourhelp

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.vitorfreitas.getyourhelp.auth.GoogleSignInHelper
import com.vitorfreitas.getyourhelp.data.MarketplaceRepository
import com.vitorfreitas.getyourhelp.data.SettingsStore
import com.vitorfreitas.getyourhelp.data.local.AppDatabase
import com.vitorfreitas.getyourhelp.data.local.TaskDraftStore
import com.vitorfreitas.getyourhelp.location.LocationService
import com.vitorfreitas.getyourhelp.ui.UserMessenger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** Created once when the app starts (registered in AndroidManifest.xml). Owns the [AppContainer]. */
class GetYourHelpApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

/**
 * The objects shared by the whole app, created once (simple manual dependency injection).
 * ViewModels get them through their factories: Firebase, the snackbar queue, GPS, Google sign-in,
 * and the on-device storage (settings in DataStore, task drafts in the Room database).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    /** For disk work that must finish even after the screen that started it has closed. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database = AppDatabase.create(appContext)

    val repository = MarketplaceRepository()
    val messenger = UserMessenger()
    val location = LocationService(appContext)
    val googleSignIn = GoogleSignInHelper(appContext)
    val settings = SettingsStore(appContext, appScope)
    val drafts = TaskDraftStore(database.taskDraftDao(), appScope)
}

/** Gives a ViewModel factory access to the [AppContainer]. */
fun CreationExtras.appContainer(): AppContainer =
    (checkNotNull(this[APPLICATION_KEY]) as GetYourHelpApplication).container
