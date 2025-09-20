package com.pouchpal.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pouchpal.app.data.DayUsage
import com.pouchpal.app.data.PreferencesRepository
import com.pouchpal.app.data.UsageRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class HomeUiState(
    val dateString: String = "",
    val todayCount: Int = 0,
    val limit: Int = 8,
    val statusMessage: String = "You are within limit",
)

class HomeViewModel(
    private val usageRepository: UsageRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    fun increment() {
        viewModelScope.launch {
            usageRepository.incrementToday()
        }
    }

    fun decrement() {
        viewModelScope.launch {
            usageRepository.decrementToday()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                usageRepository.getToday(),
                preferencesRepository.dailyLimit,
            ) { dayUsage, limit ->
                buildUiState(dayUsage, limit)
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun buildUiState(dayUsage: DayUsage, limit: Int): HomeUiState {
        val formattedDate = runCatching {
            LocalDate.parse(dayUsage.date).format(
                DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
            )
        }.getOrDefault(dayUsage.date)

        val effectiveLimit = limit.coerceAtLeast(0)
        val status = when {
            dayUsage.count < effectiveLimit -> "You are within limit"
            dayUsage.count == effectiveLimit -> "Limit reached"
            else -> "Over limit"
        }

        return HomeUiState(
            dateString = formattedDate,
            todayCount = dayUsage.count,
            limit = limit,
            statusMessage = status,
        )
    }
}
