package com.rve.systemmonitor.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.BuildConfig
import com.rve.systemmonitor.domain.model.GitHubRelease
import com.rve.systemmonitor.domain.repository.DownloadStatus
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.domain.repository.UpdateRepository
import com.rve.systemmonitor.utils.VersionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val updateRepository: UpdateRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()
    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    /**
     * Checks GitHub for a newer release.
     *
     * Auto checks (the default) stay silent: they are skipped while updates are paused or a result is
     * already on screen, and they never surface a "no update" or failure state. Manual checks triggered
     * from App Settings ignore the pause window and always report the outcome back to the user.
     */
    fun checkForUpdates(manual: Boolean = false) {
        val current = _uiState.value
        if (current is UpdateUiState.Checking ||
            current is UpdateUiState.UpToDate ||
            current is UpdateUiState.Error ||
            current is UpdateUiState.Downloading ||
            current is UpdateUiState.ReadyToInstall
        ) return
        if (!manual && current is UpdateUiState.UpdateAvailable) return

        checkJob?.cancel()
        checkJob = viewModelScope.launch {
            if (!manual) {
                val pausedUntil = settingsRepository.updatesPausedUntil.first()
                if (System.currentTimeMillis() < pausedUntil) return@launch
            }

            _uiState.value = UpdateUiState.Checking
            updateRepository.getLatestRelease()
                .onSuccess { release ->
                    if (VersionUtils.compareVersions(release.tagName, BuildConfig.VERSION_NAME) > 0) {
                        _uiState.value = UpdateUiState.UpdateAvailable(release)
                    } else {
                        _uiState.value = if (manual) {
                            UpdateUiState.UpToDate(BuildConfig.VERSION_NAME)
                        } else {
                            UpdateUiState.Idle
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.value = if (manual) {
                        UpdateUiState.Error(e.message ?: "Unknown error")
                    } else {
                        UpdateUiState.Idle
                    }
                }
        }
    }

    fun pauseUpdates(hours: Int) {
        viewModelScope.launch {
            val pausedUntil = System.currentTimeMillis() + hours * 60 * 60 * 1000L
            settingsRepository.setUpdatesPausedUntil(pausedUntil)
            _uiState.value = UpdateUiState.Idle
        }
    }

    fun downloadAndInstall(release: GitHubRelease) {
        val apkAsset = release.assets.find { it.name == VersionUtils.releaseApkAssetName }

        if (apkAsset == null) {
            _uiState.value = UpdateUiState.Error("Required '${VersionUtils.releaseApkAssetName}' not found in the latest release")
            return
        }

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            updateRepository.downloadApk(apkAsset.browserDownloadUrl).collect { status ->
                when (status) {
                    is DownloadStatus.Downloading -> {
                        _uiState.value = UpdateUiState.Downloading(status.progress)
                    }

                    is DownloadStatus.Finished -> {
                        _uiState.value = UpdateUiState.ReadyToInstall(status.file)
                    }

                    is DownloadStatus.Error -> {
                        _uiState.value = UpdateUiState.Error(status.message)
                    }

                    else -> {}
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.value = UpdateUiState.Idle
    }

    fun resetState() {
        checkJob?.cancel()
        checkJob = null
        _uiState.value = UpdateUiState.Idle
    }
}

@Immutable
sealed class UpdateUiState {
    @Immutable
    data object Idle : UpdateUiState()

    @Immutable
    data object Checking : UpdateUiState()

    @Immutable
    data class UpdateAvailable(val release: GitHubRelease) : UpdateUiState()

    @Immutable
    data class UpToDate(val version: String) : UpdateUiState()

    @Immutable
    data class Downloading(val progress: Float) : UpdateUiState()

    @Immutable
    data class ReadyToInstall(val file: File) : UpdateUiState()

    @Immutable
    data class Error(val message: String) : UpdateUiState()
}
