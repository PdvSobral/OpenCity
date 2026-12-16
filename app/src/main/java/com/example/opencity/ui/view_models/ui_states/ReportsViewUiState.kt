package com.example.opencity.ui.view_models.ui_states

interface ReportsViewUiState {
    data object Loading : ReportsViewUiState
    data object Success : ReportsViewUiState
    data class Error(val msg: String) : ReportsViewUiState
}
