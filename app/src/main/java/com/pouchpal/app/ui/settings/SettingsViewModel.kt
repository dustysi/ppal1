package com.pouchpal.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pouchpal.app.data.PreferencesRepository
import com.pouchpal.app.data.UsageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val limitInput: String = "8",
    val isSaveEnabled: Boolean = true,
)

class SettingsViewModel(
    private val usageRepository: UsageRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observeLimit()
    }

    fun onLimitChange(newValue: String) {
        val sanitized = newValue.filter { it.isDigit() }
        val canSave = sanitized.toIntOrNull() != null
        _uiState.update { current ->
            current.copy(limitInput = sanitized, isSaveEnabled = canSave)
        }
    }

    fun saveLimit() {
        val value = _uiState.value.limitInput.toIntOrNull() ?: return
        viewModelScope.launch {
            preferencesRepository.setDailyLimit(value)
        }
    }

    fun resetToday() {
        viewModelScope.launch {
            usageRepository.setTodayToZero()
        }
    }

    private fun observeLimit() {
        viewModelScope.launch {
            preferencesRepository.dailyLimit.collect { limit ->
                _uiState.update {
                    it.copy(limitInput = limit.coerceAtLeast(0).toString(), isSaveEnabled = true)
                }
            }
        }
    }
}
