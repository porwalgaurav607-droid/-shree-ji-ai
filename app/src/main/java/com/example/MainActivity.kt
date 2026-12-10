package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.config.configureAppCheck
import com.example.data.PreferencesManager
import com.example.ui.ShreeJiMainShell
import com.example.ui.ShreeJiViewModel
import com.example.ui.theme.ShreeJiTheme
import com.example.util.TtsManager
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : FragmentActivity() {

    private lateinit var ttsManager: TtsManager
    private lateinit var prefsManager: PreferencesManager
    private var activeViewModel: ShreeJiViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        ttsManager = TtsManager(applicationContext)
        prefsManager = PreferencesManager(applicationContext)

        val firestoreDb = FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))

        setContent {
            val vm: ShreeJiViewModel = viewModel(
                factory = ShreeJiViewModel.provideFactory(
                    db = firestoreDb,
                    prefs = prefsManager,
                    ttsManager = ttsManager
                )
            )
            activeViewModel = vm
            LaunchedEffect(Unit) {
                vm.handleIncomingIntent(intent)
            }
            val appSettings by vm.appSettings.collectAsStateWithLifecycle()
            val globalConfig by vm.globalConfig.collectAsStateWithLifecycle()
            val effectiveThemePreset = if (appSettings.themePreset == "admin_default" || appSettings.themePreset.isBlank()) {
                globalConfig.appThemePreset
            } else {
                appSettings.themePreset
            }

            ShreeJiTheme(
                darkTheme = appSettings.isDarkTheme,
                themePresetId = effectiveThemePreset
            ) {
                ShreeJiMainShell(viewModel = vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        activeViewModel?.handleIncomingIntent(intent)
    }

    override fun onDestroy() {
        if (::ttsManager.isInitialized) {
            ttsManager.shutdown()
        }
        super.onDestroy()
    }
}
