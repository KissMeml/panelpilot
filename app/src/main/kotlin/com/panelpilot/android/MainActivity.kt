package com.panelpilot.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.panelpilot.android.ui.AppViewModel
import com.panelpilot.android.ui.components.MiuixBackground
import com.panelpilot.android.ui.components.MiuixLaunchScreen
import com.panelpilot.android.ui.screens.HomeScreen
import com.panelpilot.android.ui.screens.SetupScreen
import com.panelpilot.android.ui.theme.PanelPilotTheme
import kotlinx.coroutines.delay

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
    var minDelayDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(1100)
        minDelayDone = true
    }

    MiuixBackground {
        when {
            !loaded || !minDelayDone -> MiuixLaunchScreen()
            config == null -> SetupScreen(viewModel)
            else -> HomeScreen(viewModel)
        }
    }
}
