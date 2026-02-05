package com.industry.assistant.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.industry.assistant.data.api.RetrofitClient
import com.industry.assistant.data.database.ChatDatabase
import com.industry.assistant.data.model.INDUSTRY_TEMPLATES
import com.industry.assistant.data.preferences.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val serverUrl: String = "",
    val aliyunAccessKey: String = "",
    val aliyunAccessKeySecret: String = "",
    val themeMode: String = "light",
    val currentIndustry: String = "general",
    val isSaving: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val database: ChatDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    val industryTemplates = INDUSTRY_TEMPLATES

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.serverUrl.collect { url ->
                _uiState.value = _uiState.value.copy(serverUrl = url)
            }
        }
        viewModelScope.launch {
            settingsRepository.aliyunAccessKey.collect { key ->
                _uiState.value = _uiState.value.copy(aliyunAccessKey = key)
            }
        }
        viewModelScope.launch {
            settingsRepository.aliyunAccessKeySecret.collect { secret ->
                _uiState.value = _uiState.value.copy(aliyunAccessKeySecret = secret)
            }
        }
        viewModelScope.launch {
            settingsRepository.themeMode.collect { mode ->
                _uiState.value = _uiState.value.copy(themeMode = mode)
            }
        }
        viewModelScope.launch {
            settingsRepository.currentIndustry.collect { industry ->
                _uiState.value = _uiState.value.copy(currentIndustry = industry)
            }
        }
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            settingsRepository.saveServerUrl(url)
            RetrofitClient.updateBaseUrl(url)
            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }

    fun updateAliyunKeys(accessKey: String, secret: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            settingsRepository.saveAliyunKeys(accessKey, secret)
            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            settingsRepository.saveThemeMode(mode)
        }
    }

    fun updateIndustry(industry: String) {
        viewModelScope.launch {
            settingsRepository.saveCurrentIndustry(industry)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            database.chatMessageDao().deleteAll()
        }
    }
}
