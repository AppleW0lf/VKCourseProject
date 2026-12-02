package com.example.vkcourseproject.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vkcourseproject.domain.AppDetailsRepository
import com.example.vkcourseproject.domain.AppItem
import com.example.vkcourseproject.domain.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repository: AppRepository,
    private val appDetailsRepository: AppDetailsRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private val _showcaseApps = MutableStateFlow<List<AppItem>>(emptyList())
    val showcaseApps: StateFlow<List<AppItem>> = _showcaseApps.asStateFlow()
    private var installJob: Job? = null
    private var currentAppId: String = ""
    fun loadData(appId: String) {
        currentAppId = appId
        viewModelScope.launch {
            appDetailsRepository.fetchAndSaveAppDetails(appId)
        }
        observeAppDetails(appId)
        loadShowcase()
    }

    private fun observeAppDetails(appId: String) {
        viewModelScope.launch {
            appDetailsRepository.observeAppDetails(appId)
                .catch { _state.value = AppDetailsState.Error("Ошибка БД")
                    Log.e("AppDetailsVM", "Flow error: ${it.message}")}
                .collect { appItem ->
                    Log.d("AppDetailsVM", "Collected item: $appItem")
                    if (appItem != null) {

                        val currentState = _state.value
                        val currentInstallState = (currentState as? AppDetailsState.Content)?.installState ?: InstallState.NotInstalled
                        val currentShowcase = (currentState as? AppDetailsState.Content)?.showcaseApps ?: emptyList()

                        _state.value = AppDetailsState.Content(
                            app = appItem,
                            showcaseApps = currentShowcase,
                            installState = currentInstallState
                        )
                    }
                    else Log.w("AppDetailsVM", "AppItem is null for id: $appId")
                }
        }
    }
    private fun loadShowcase() {
        viewModelScope.launch {
            try {
                val showcase = repository.getShowcaseApps()
                _state.update { current ->
                    if (current is AppDetailsState.Content) current.copy(showcaseApps = showcase) else current
                }
            } catch (e: Exception) {
            }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            appDetailsRepository.toggleWishlist(currentAppId)
        }
    }
    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            _state.update {
                (it as AppDetailsState.Content).copy(installState = InstallState.NotInstalled)
            }
        } else {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        try {
            for (progress in 0..100 step 5) {
                delay(150)
                _state.update {
                    (it as AppDetailsState.Content).copy(
                        installState = InstallState.Installing(progress)
                    )
                }
            }
            _state.update {
                (it as AppDetailsState.Content).copy(installState = InstallState.Installed)
            }
        } catch (e: Exception) {
        }
    }
}