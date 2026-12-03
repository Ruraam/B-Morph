package com.ruraam.bmorph.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ruraam.bmorph.R
import com.ruraam.bmorph.core.AppEntry

const val HOME_SCREEN_TAG = "home-screen"
const val DRAWER_SCREEN_TAG = "drawer-screen"
const val DEFAULT_LAUNCHER_STATUS_TAG = "default-launcher-status"
const val SET_DEFAULT_LAUNCHER_TAG = "set-default-launcher"
const val OPEN_DRAWER_TAG = "open-drawer"
const val CATALOG_LOADING_TAG = "catalog-loading"
const val CATALOG_EMPTY_TAG = "catalog-empty"
const val CATALOG_ERROR_TAG = "catalog-error"
const val APP_GRID_TAG = "app-grid"

fun appItemTag(entry: AppEntry): String =
    "app-item:${entry.key.packageName}/${entry.key.className}/${entry.key.userSerial}"

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongParameterList")
@Composable
fun LauncherScreen(
    state: LauncherUiState,
    onSetDefaultLauncher: () -> Unit,
    onOpenDefaultSettings: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onRetry: () -> Unit,
    onMessageConsumed: () -> Unit,
    iconLoader: suspend (AppEntry) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    var showDrawer by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.launchMessage) {
        val message = state.launchMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onMessageConsumed()
    }

    BackHandler(enabled = showDrawer) {
        showDrawer = false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (showDrawer) {
                            stringResource(
                                R.string.drawer_title,
                            )
                        } else {
                            stringResource(R.string.home_title)
                        },
                    )
                },
                navigationIcon = {
                    if (showDrawer) {
                        OutlinedButton(
                            onClick = { showDrawer = false },
                            modifier = Modifier.padding(start = 8.dp),
                        ) {
                            Text(stringResource(R.string.home_close_drawer))
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (showDrawer) {
            AppDrawer(
                state = state.catalog,
                onLaunch = onLaunch,
                onRetry = onRetry,
                iconLoader = iconLoader,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag(DRAWER_SCREEN_TAG),
            )
        } else {
            HomePane(
                state = state,
                onSetDefaultLauncher = onSetDefaultLauncher,
                onOpenDefaultSettings = onOpenDefaultSettings,
                onOpenDrawer = { showDrawer = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag(HOME_SCREEN_TAG),
            )
        }
    }
}

@Composable
private fun HomePane(
    state: LauncherUiState,
    onSetDefaultLauncher: () -> Unit,
    onOpenDefaultSettings: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val statusText = if (state.isDefaultLauncher) {
                    stringResource(R.string.home_default_launcher)
                } else {
                    stringResource(R.string.home_not_default_launcher)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag(DEFAULT_LAUNCHER_STATUS_TAG),
                )

                if (!state.isDefaultLauncher) {
                    if (state.canRequestDefaultLauncher) {
                        Button(
                            onClick = onSetDefaultLauncher,
                            modifier = Modifier.testTag(SET_DEFAULT_LAUNCHER_TAG),
                        ) {
                            Text(stringResource(R.string.home_set_default))
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.home_role_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        OutlinedButton(onClick = onOpenDefaultSettings) {
                            Text(stringResource(R.string.home_open_default_settings))
                        }
                    }
                } else {
                    OutlinedButton(onClick = onOpenDefaultSettings) {
                        Text(stringResource(R.string.home_open_default_settings))
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val appCount = (state.catalog as? CatalogUiState.Ready)?.apps?.size ?: 0
                Text(
                    text = pluralStringResource(R.plurals.home_apps_count, appCount, appCount),
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag(OPEN_DRAWER_TAG),
                ) {
                    Text(stringResource(R.string.home_open_drawer))
                }
            }
        }

        when (state.catalog) {
            CatalogUiState.Loading -> LoadingState(Modifier.fillMaxWidth())

            is CatalogUiState.Error -> ErrorState(
                message = state.catalog.message,
                onRetry = onOpenDrawer,
                modifier = Modifier.fillMaxWidth(),
            )

            is CatalogUiState.Empty, is CatalogUiState.Ready -> Unit
        }
    }
}

@Composable
private fun AppDrawer(
    state: CatalogUiState,
    onLaunch: (AppEntry) -> Unit,
    onRetry: () -> Unit,
    iconLoader: suspend (AppEntry) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (state) {
            CatalogUiState.Loading -> LoadingState(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(CATALOG_LOADING_TAG),
            )

            is CatalogUiState.Empty -> EmptyState(
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(CATALOG_EMPTY_TAG),
            )

            is CatalogUiState.Error -> ErrorState(
                message = state.message,
                onRetry = onRetry,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .testTag(CATALOG_ERROR_TAG),
            )

            is CatalogUiState.Ready -> AppGrid(
                apps = state.apps,
                partialFailures = state.partialFailures,
                onLaunch = onLaunch,
                iconLoader = iconLoader,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun AppGrid(
    apps: List<AppEntry>,
    partialFailures: Int,
    onLaunch: (AppEntry) -> Unit,
    iconLoader: suspend (AppEntry) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (partialFailures > 0) {
            Text(
                text = stringResource(R.string.catalog_partial),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag(APP_GRID_TAG),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(apps, key = { "${it.key.packageName}/${it.key.className}/${it.key.userSerial}" }) { entry ->
                AppGridItem(
                    entry = entry,
                    onLaunch = onLaunch,
                    iconLoader = iconLoader,
                )
            }
        }
    }
}

@Composable
private fun AppGridItem(
    entry: AppEntry,
    onLaunch: (AppEntry) -> Unit,
    iconLoader: suspend (AppEntry) -> ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val icon by produceState<ImageBitmap?>(initialValue = null, key1 = entry.key) {
        value = iconLoader(entry)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = entry.label) { onLaunch(entry) }
            .padding(8.dp)
            .testTag(appItemTag(entry)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Image(
                bitmap = icon!!,
                contentDescription = entry.label,
                modifier = Modifier.size(56.dp),
            )
        } else {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {}
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = entry.label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = if (entry.enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator()
        Text(stringResource(R.string.catalog_loading))
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.catalog_empty),
        modifier = modifier.padding(24.dp),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Button(onClick = onRetry) {
            Text(stringResource(R.string.catalog_retry))
        }
    }
}
