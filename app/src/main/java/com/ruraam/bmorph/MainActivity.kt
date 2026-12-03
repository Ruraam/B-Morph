package com.ruraam.bmorph

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ruraam.bmorph.apps.AndroidLauncherAppsSource
import com.ruraam.bmorph.apps.LauncherAppsRepository
import com.ruraam.bmorph.home.HomeRoleController
import com.ruraam.bmorph.ui.LauncherScreen
import com.ruraam.bmorph.ui.LauncherViewModel
import com.ruraam.bmorph.ui.theme.BMorphTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.Factory(
            application = application,
            repository = LauncherAppsRepository(AndroidLauncherAppsSource(applicationContext)),
            homeRoleController = HomeRoleController(applicationContext),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val roleLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) {
                viewModel.refreshHomeRole()
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshHomeRole()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            BMorphTheme {
                LauncherScreen(
                    state = state,
                    onSetDefaultLauncher = {
                        viewModel.defaultLauncherIntent()?.let(roleLauncher::launch)
                    },
                    onOpenDefaultSettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                        } catch (_: Exception) {
                            // No system home settings activity available.
                        }
                    },
                    onLaunch = viewModel::launch,
                    onRetry = viewModel::refreshCatalog,
                    onMessageConsumed = viewModel::consumeLaunchMessage,
                    iconLoader = viewModel::icon,
                )
            }
        }
    }
}
