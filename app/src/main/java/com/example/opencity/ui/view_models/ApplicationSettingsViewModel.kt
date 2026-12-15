package com.example.opencity.ui.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opencity.data.AppSettings
import com.example.opencity.data.AppSettingsInterface
import com.example.opencity.data.LanguageRepositoryInterface
import com.example.opencity.data.Settings
import com.example.opencity.models.AppLanguage
import com.example.opencity.models.enums.DarkModeType
import com.example.opencity.models.enums.MapOrientationMode
import com.example.opencity.ui.view_models.ui_states.ApplicationSettingsViewUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException


class ApplicationSettingsViewModel(
    private val settingsRepo: AppSettingsInterface,
    private val languageRepository: LanguageRepositoryInterface,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ApplicationSettingsViewUiState>(ApplicationSettingsViewUiState.Loading)
    private val _currentSettings = MutableStateFlow(AppSettings()) // Loads defaults

    val uiState: StateFlow<ApplicationSettingsViewUiState> = _uiState.asStateFlow()
    val currentSettings: StateFlow<AppSettings> = _currentSettings.asStateFlow()

    // carrega os dados uma vez, quando o ViewModel é criado
    init { carregar() }

    private fun carregar() {
        viewModelScope.launch {
            _uiState.value = ApplicationSettingsViewUiState.Loading
            settingsRepo.getSettings().catch { e ->
                if (e is IOException) { _uiState.value = ApplicationSettingsViewUiState.Error("Error when loading settings!") }
                else { throw e }
            }.collect { settings ->
                _currentSettings.value = settings
                _uiState.value = ApplicationSettingsViewUiState.Success
            }
        }
    }


    fun setInterfaceMode(mode: DarkModeType) { viewModelScope.launch { settingsRepo.setSettingValue(Settings.THEME_MODE, mode) } }
    fun setServerAddress(url: String) { viewModelScope.launch { settingsRepo.setSettingValue(Settings.SERVER_ADDRESS, url) } }
    fun setMapOrientationMode(mode: MapOrientationMode) { viewModelScope.launch { settingsRepo.setSettingValue(Settings.MAP_ORIENTATION_MODE, mode) } }
    fun saveKeepScreenOn(mode: Boolean) { viewModelScope.launch { settingsRepo.setSettingValue(Settings.KEEP_SCREEN_ON, mode) } }


    fun getLanguages(): List<AppLanguage> { return languageRepository.getLanguages() }
    fun setAppLanguage(newLang: AppLanguage) { languageRepository.setAppLanguage(newLang) }
    fun getAppLanguage(): AppLanguage? { return languageRepository.getAppLanguage() }
}
