package com.monolith.tv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.monolith.tv.data.InputRepositoryImpl
import com.monolith.tv.data.LauncherRepositoryImpl
import com.monolith.tv.data.SettingsRepositoryImpl
import com.monolith.tv.ui.screen.LauncherScreen

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels {
        viewModelFactory {
            initializer {
                LauncherViewModel(
                    LauncherRepositoryImpl(applicationContext),
                    SettingsRepositoryImpl(applicationContext),
                    InputRepositoryImpl(applicationContext),
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen(viewModel) }
        window.setBackgroundDrawable(null)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.closeOverlay()
    }
}
