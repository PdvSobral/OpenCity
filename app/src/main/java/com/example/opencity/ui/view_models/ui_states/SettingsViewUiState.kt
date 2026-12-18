package com.example.opencity.ui.view_models.ui_states

interface SettingsViewUiState {
    data object Loading : SettingsViewUiState
    data object Success : SettingsViewUiState
    data class Error(val msg: String) : SettingsViewUiState
}
