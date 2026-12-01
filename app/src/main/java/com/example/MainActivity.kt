package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.OgDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.OgRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.navigation.OgNavHost
import com.example.ui.theme.OGInstagramTheme
import com.example.ui.viewmodel.OgViewModel
import com.example.ui.viewmodel.OgViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = OgDatabase.getInstance(applicationContext)
        val prefsManager = PreferencesManager(applicationContext)
        val repository = OgRepository(applicationContext, db, prefsManager)
        val aiRepository = PlaceholderAiRepository()
        val factory = OgViewModelFactory(repository, aiRepository)

        setContent {
            val viewModel: OgViewModel = viewModel(factory = factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            OGInstagramTheme(
                darkTheme = prefs.darkModeEnabled,
                textScale = prefs.textScale,
                reducedMotion = prefs.reducedMotion
            ) {
                OgNavHost(viewModel = viewModel)
            }
        }
    }
}
