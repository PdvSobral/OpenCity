package com.example.opencity.ui.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opencity.models.Report
import com.example.opencity.models.enums.MapOrientationMode
import com.example.opencity.data.AppSettingsInterface
import com.example.opencity.data.ReportsError
import com.example.opencity.data.ReportsRepositoryInterface
import com.example.opencity.data.ReportsRepositoryResult
import com.example.opencity.ui.view_models.MapReportResult.*
import com.example.opencity.ui.view_models.ui_states.MapViewUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException


sealed interface MapReportResult {
    data class Success(val report: Report) : MapReportResult
    data object NotFound : MapReportResult
    data object LoadError : MapReportResult
}


class MapViewModel(
    private val settingsRepo: AppSettingsInterface,
    private val reportsRepo: ReportsRepositoryInterface,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MapViewUiState>(MapViewUiState.Loading)
    private val _compassOrientation = MutableStateFlow(MapOrientationMode.NORTH_UP)

    val uiState: StateFlow<MapViewUiState> = _uiState.asStateFlow()
    val compassOrientation: StateFlow<MapOrientationMode> = _compassOrientation.asStateFlow()

    init { carregar() }

    private fun carregar() {
        viewModelScope.launch {
            _uiState.value = MapViewUiState.Loading
            settingsRepo.getSettings().catch { e ->
                if (e is IOException) { _uiState.value = MapViewUiState.Error("Error when loading!") }
                else { throw e }
            }.collect { settings ->
                _compassOrientation.value = settings.mapOrientationMode
                _uiState.value = MapViewUiState.Success
            }
        }
    }

    suspend fun getReportById(reportId: Int): MapReportResult {
        return when (val result = reportsRepo.getReportById(reportId)) {
            is ReportsRepositoryResult.Success -> Success(result.value)
            is ReportsRepositoryResult.Failure -> {
                when (result.error) {
                    is ReportsError.NotFound -> NotFound
                    is ReportsError.StorageError,
                    is ReportsError.IdMismatch -> LoadError
                }
            }
        }
    }
}
