package com.example.opencity.ui.view_models.ui_states

interface ApplicationSettingsViewUiState {
    data object Loading : ApplicationSettingsViewUiState
    data object Success : ApplicationSettingsViewUiState
    data class Error(val msg: String) : ApplicationSettingsViewUiState
}
