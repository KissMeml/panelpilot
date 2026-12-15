package com.panelpilot.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panelpilot.android.ui.AppViewModel
import com.panelpilot.android.ui.components.MiuixBackground
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.screens.HomeScreen
import com.panelpilot.android.ui.screens.SetupScreen
import com.panelpilot.android.ui.theme.PanelPilotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PanelPilotTheme {
                PanelPilotRoot()
            }
        }
    }
}

@Composable
fun PanelPilotRoot(viewModel: AppViewModel = viewModel()) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val loaded by viewModel.configLoaded.collectAsStateWithLifecycle()

    MiuixBackground {
        when {
            !loaded -> MiuixLoadingView()
            config == null -> SetupScreen(viewModel)
            else -> HomeScreen(viewModel)
        }
    }
}
