package com.example.opencity.ui.view_models.ui_states

interface MapViewUiState {
    data object Loading : MapViewUiState
    data object Success : MapViewUiState
    data class Error(val msg: String) : MapViewUiState
}
