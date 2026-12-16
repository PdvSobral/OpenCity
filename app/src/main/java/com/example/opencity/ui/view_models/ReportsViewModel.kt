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
import com.example.opencity.ui.view_models.ui_states.ReportsViewUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException


sealed interface ReportsViewModelResult<out T> {
    data class Success<T>(val value: T) : ReportsViewModelResult<T>
    data object NotFound : ReportsViewModelResult<Nothing>
    data object LoadError : ReportsViewModelResult<Nothing>
    data object Loading : ReportsViewModelResult<Nothing>
}


class ReportsViewModel(
    private val reportsRepo: ReportsRepositoryInterface,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ReportsViewUiState>(ReportsViewUiState.Loading)
    private val _reportsList = MutableStateFlow<ReportsViewModelResult<List<Report>>>(ReportsViewModelResult.Loading)

    val uiState: StateFlow<ReportsViewUiState> = _uiState.asStateFlow()
    val reportsList: StateFlow<ReportsViewModelResult<List<Report>>> = _reportsList.asStateFlow()

    init { carregar() }

    private fun carregar() {
        viewModelScope.launch {
            _uiState.value = ReportsViewUiState.Loading
            // in case we need to do something
            // I though of making the reports load here, but then I was afraid because reloading.
            // by moving the "ônus" to the screen, I'm forcing a reload everytime the user opens
            // the other method would be putting a loop to load, or making the api send events
            // like this the user is forced to load the reports every time he opens the screen.
            // it is dumb, but ok.
            // wait, I can make a load/reload.
            // hum...
            // k, let's do that.
            // so now, the model auto loads, but there is a refresh to, well, refresh
            _reportsList.value = when (val result = reportsRepo.getReports()) {
                is ReportsRepositoryResult.Success -> ReportsViewModelResult.Success(result.value)
                is ReportsRepositoryResult.Failure -> { ReportsViewModelResult.LoadError } // For any error simply report Load Error
            }
            _uiState.value = ReportsViewUiState.Success
        }
    }

    suspend fun getReportById(reportId: Int): ReportsViewModelResult<Report> {
        return when (val result = reportsRepo.getReportById(reportId)) {
            is ReportsRepositoryResult.Success -> ReportsViewModelResult.Success(result.value)
            is ReportsRepositoryResult.Failure -> {
                when (result.error) {
                    is ReportsError.NotFound -> ReportsViewModelResult.NotFound
                    is ReportsError.StorageError,
                    is ReportsError.IdMismatch -> ReportsViewModelResult.LoadError
                }
            }
        }
    }

    fun refreshReports() {
        viewModelScope.launch {
            _reportsList.value = ReportsViewModelResult.Loading
            _reportsList.value = when (val result = reportsRepo.getReports()) {
                is ReportsRepositoryResult.Success -> ReportsViewModelResult.Success(result.value)
                is ReportsRepositoryResult.Failure -> { ReportsViewModelResult.LoadError } // For any error simply report Load Error
            }
        }
    }
}
