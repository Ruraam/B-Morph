package com.ruraam.bmorph.ui

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ruraam.bmorph.R
import com.ruraam.bmorph.apps.CatalogChange
import com.ruraam.bmorph.apps.CatalogSnapshot
import com.ruraam.bmorph.apps.LaunchResult
import com.ruraam.bmorph.apps.LauncherAppsRepository
import com.ruraam.bmorph.core.AppCatalog
import com.ruraam.bmorph.core.AppEntry
import com.ruraam.bmorph.home.HomeRoleController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    data class Ready(val apps: List<AppEntry>, val partialFailures: Int = 0) : CatalogUiState

    data class Empty(val partialFailures: Int = 0) : CatalogUiState

    data class Error(val message: String) : CatalogUiState
}

data class LauncherUiState(
    val catalog: CatalogUiState = CatalogUiState.Loading,
    val isDefaultLauncher: Boolean = false,
    val canRequestDefaultLauncher: Boolean = false,
    val launchMessage: String? = null,
)

class LauncherViewModel(
    application: Application,
    private val repository: LauncherAppsRepository,
    private val homeRoleController: HomeRoleController,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var fullLoadJob: Job? = null
    private val packageJobs = mutableMapOf<Pair<String, Long>, Job>()
    private var catalogGeneration = 0L

    init {
        repository.register()
        observeChanges()
        refreshHomeRole()
        refreshCatalog()
    }

    fun refreshHomeRole() {
        _uiState.update {
            it.copy(
                isDefaultLauncher = homeRoleController.isHeld,
                canRequestDefaultLauncher = homeRoleController.isAvailable,
            )
        }
    }

    fun refreshCatalog() {
        catalogGeneration += 1
        val generation = catalogGeneration
        fullLoadJob?.cancel()
        packageJobs.values.forEach(Job::cancel)
        packageJobs.clear()
        _uiState.update { state ->
            if (state.catalog is CatalogUiState.Ready) state else state.copy(catalog = CatalogUiState.Loading)
        }
        fullLoadJob = viewModelScope.launch {
            try {
                val snapshot = repository.loadAll()
                if (generation == catalogGeneration) {
                    applySnapshot(snapshot)
                }
            } catch (_: CancellationException) {
                throw CancellationException()
            } catch (_: Exception) {
                if (generation == catalogGeneration) {
                    _uiState.update { it.copy(catalog = CatalogUiState.Error(errorMessage())) }
                }
            }
        }
    }

    fun launch(entry: AppEntry) {
        viewModelScope.launch {
            val message = when (repository.launch(entry)) {
                LaunchResult.Success -> null
                is LaunchResult.Unavailable -> unavailableMessage(entry)
                is LaunchResult.PermissionDenied -> permissionDeniedMessage(entry)
                is LaunchResult.Failed -> failedMessage(entry)
            }
            if (message != null) {
                _uiState.update { it.copy(launchMessage = message) }
                refreshCatalog()
            }
        }
    }

    fun consumeLaunchMessage() {
        _uiState.update { it.copy(launchMessage = null) }
    }

    fun defaultLauncherIntent() = homeRoleController.createRequestIntent()

    suspend fun icon(entry: AppEntry): ImageBitmap? = repository.icon(entry)

    private fun observeChanges() {
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    is CatalogChange.PackageChanged -> refreshPackage(change.packageName, change.userSerial)
                    CatalogChange.ProfilesChanged -> refreshCatalog()
                }
            }
        }
    }

    private fun refreshPackage(packageName: String, userSerial: Long) {
        val generation = catalogGeneration
        val key = packageName to userSerial
        packageJobs[key]?.cancel()
        packageJobs[key] = viewModelScope.launch {
            try {
                val replacements = repository.loadPackage(packageName, userSerial)
                if (generation != catalogGeneration) return@launch
                _uiState.update { state ->
                    val currentApps = currentApps(state) ?: return@update state
                    val merged = AppCatalog.mergePackage(currentApps, packageName, userSerial, replacements)
                    val failures = currentFailures(state)
                    state.copy(catalog = catalogState(merged, failures))
                }
            } catch (_: CancellationException) {
                throw CancellationException()
            } catch (_: Exception) {
                if (generation == catalogGeneration) {
                    refreshCatalog()
                }
            } finally {
                if (packageJobs[key]?.isCompleted == true) {
                    packageJobs.remove(key)
                }
            }
        }
    }

    private fun currentApps(state: LauncherUiState): List<AppEntry>? = when (val catalog = state.catalog) {
        is CatalogUiState.Ready -> catalog.apps
        is CatalogUiState.Empty -> emptyList()
        else -> null
    }

    private fun currentFailures(state: LauncherUiState): Int = when (val catalog = state.catalog) {
        is CatalogUiState.Ready -> catalog.partialFailures
        is CatalogUiState.Empty -> catalog.partialFailures
        else -> 0
    }

    private fun applySnapshot(snapshot: CatalogSnapshot) {
        _uiState.update {
            it.copy(catalog = catalogState(snapshot.apps, snapshot.failures.size))
        }
    }

    private fun catalogState(apps: List<AppEntry>, failures: Int): CatalogUiState = if (apps.isEmpty()) {
        if (failures > 0) CatalogUiState.Error(errorMessage()) else CatalogUiState.Empty()
    } else {
        CatalogUiState.Ready(apps, failures)
    }

    private fun unavailableMessage(entry: AppEntry): String =
        getApplication<Application>().getString(R.string.launch_unavailable, entry.label)

    private fun permissionDeniedMessage(entry: AppEntry): String =
        getApplication<Application>().getString(R.string.launch_permission_denied, entry.label)

    private fun failedMessage(entry: AppEntry): String =
        getApplication<Application>().getString(R.string.launch_failed, entry.label)

    private fun errorMessage(): String = getApplication<Application>().getString(R.string.catalog_error)

    override fun onCleared() {
        repository.unregister()
        fullLoadJob?.cancel()
        packageJobs.values.forEach(Job::cancel)
        super.onCleared()
    }

    class Factory(
        private val application: Application,
        private val repository: LauncherAppsRepository,
        private val homeRoleController: HomeRoleController,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LauncherViewModel::class.java))
            return LauncherViewModel(application, repository, homeRoleController) as T
        }
    }
}
