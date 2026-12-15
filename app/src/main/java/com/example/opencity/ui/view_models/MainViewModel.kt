package com.example.opencity.ui.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opencity.models.AppLanguage
import com.example.opencity.models.enums.DarkModeType
import com.example.opencity.data.AppSettingsInterface
import com.example.opencity.data.LanguageRepositoryInterface
import com.example.opencity.data.ServerError
import com.example.opencity.data.ServerRepository
import com.example.opencity.data.ServerRepositoryResult
import com.example.opencity.data.Settings
import com.example.opencity.models.api.ServerStatus
import com.example.opencity.ui.view_models.ui_states.MainViewUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException
import android.util.Log



sealed interface ServerStatusResult {
    data class Success(val status: ServerStatus) : ServerStatusResult
    data class Failure(val error: ServerError) : ServerStatusResult
}

// recebe o repositório
class MainViewModel(
    private val settingsRepo: AppSettingsInterface,
    private val languageRepository: LanguageRepositoryInterface,
    private val serverRepository: ServerRepository,
    private val setBaseUrl: (String) -> Unit,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MainViewUiState>(MainViewUiState.Loading)
    private val _theme = MutableStateFlow(DarkModeType.AUTO)
    private val _keepScreenOn = MutableStateFlow(false)
    val uiState: StateFlow<MainViewUiState> = _uiState.asStateFlow()
    val theme: StateFlow<DarkModeType> = _theme.asStateFlow()
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    // carrega os dados uma vez, quando o ViewModel é criado
    init { carregar() }

    private fun carregar() {
        viewModelScope.launch {
            _uiState.value = MainViewUiState.Loading
            settingsRepo.getSettings().catch { e ->
                if (e is IOException) { _uiState.value = MainViewUiState.Error("Error when loading server address and/or language!") }
                else { throw e }
            }.collect { settings ->
                _theme.value = settings.themeMode
                _keepScreenOn.value = settings.keepScreenOn
                if (settings.serverAddress.takeIf { it.isNotBlank() } == null) { _uiState.value = MainViewUiState.ServerAddressNeeded }
                else {
                    setBaseUrl(settings.serverAddress) // will also need it's own validation system
                    _uiState.value = MainViewUiState.Success
                }
            }
        }
    }

    fun setApiAddress(address: String) { setBaseUrl(address) }

    suspend fun getServerStatus(): ServerStatusResult {
        return when (val result = serverRepository.getServerInfo()) {
            is ServerRepositoryResult.Success -> ServerStatusResult.Success(result.value)
            is ServerRepositoryResult.Failure -> {
                Log.d("MainViewModel", "Failure in API Server Status retrival: ${result.error}")
                ServerStatusResult.Failure(result.error)
            }
        }
    }

    fun setServerAddress(address: String) {
        viewModelScope.launch {
            setBaseUrl(address) // will need check
            settingsRepo.setSettingValue(Settings.SERVER_ADDRESS, address)
        }
    }

    fun getLanguages(): List<AppLanguage> { return languageRepository.getLanguages() }

    fun setAppLanguage(newLang: AppLanguage) { languageRepository.setAppLanguage(newLang) }

    fun getAppLanguage(): AppLanguage? { return languageRepository.getAppLanguage() }
}
