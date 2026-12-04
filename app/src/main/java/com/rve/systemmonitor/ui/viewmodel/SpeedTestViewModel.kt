package com.rve.systemmonitor.ui.viewmodel

import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.domain.model.SpeedTestFailureReason
import com.rve.systemmonitor.domain.model.SpeedTestPhase
import com.rve.systemmonitor.domain.model.SpeedTestState
import com.rve.systemmonitor.domain.repository.SpeedTestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
class SpeedTestViewModel @Inject constructor(
    private val speedTestRepository: SpeedTestRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SpeedTestState>(SpeedTestState.Idle)
    val uiState: StateFlow<SpeedTestState> = _uiState.asStateFlow()

    private var testJob: Job? = null

    fun startTest() {
        if (testJob?.isActive == true) return
        _uiState.value = SpeedTestState.Running(phase = SpeedTestPhase.PING, progress = 0f)
        testJob = viewModelScope.launch {
            speedTestRepository.runSpeedTest()
                .catch { e ->
                    val airplaneModeOn = Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
                    emit(
                        SpeedTestState.Failed(
                            message = e.message ?: "",
                            reason = if (airplaneModeOn) SpeedTestFailureReason.AIRPLANE_MODE else SpeedTestFailureReason.NETWORK,
                        ),
                    )
                }
                .collect { _uiState.value = it }
        }
    }

    fun cancelTest() {
        testJob?.cancel()
        testJob = null
        _uiState.value = SpeedTestState.Idle
    }
}
