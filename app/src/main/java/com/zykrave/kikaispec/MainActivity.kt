package com.zykrave.kikaispec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zykrave.kikaispec.core.design.KikaiSpecTheme
import com.zykrave.kikaispec.ui.KikaiSpecApp
import com.zykrave.kikaispec.ui.KikaiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as KikaiSpecApplication).container
        val viewModel = ViewModelProvider(
            this,
            KikaiViewModel.Factory(container)
        )[KikaiViewModel::class.java]

        setContent {
            val prefsLoaded by viewModel.initialPreferencesLoaded.collectAsStateWithLifecycle()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            if (prefsLoaded) {
                KikaiSpecTheme(
                    themeMode = prefs.themeMode,
                    accentPreset = prefs.accentPreset,
                    useDynamicAccent = prefs.useDynamicAccent
                ) {
                    KikaiSpecApp(viewModel = viewModel)
                }
            }
        }
    }
}
