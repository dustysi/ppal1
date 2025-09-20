package com.pouchpal.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pouchpal.app.data.DayUsage
import com.pouchpal.app.data.UsageRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HistoryItem(
    val displayDate: String,
    val count: Int,
)

data class HistoryUiState(
    val items: List<HistoryItem> = emptyList(),
)

class HistoryViewModel(
    private val usageRepository: UsageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        observeHistory()
    }

    private fun observeHistory() {
        viewModelScope.launch {
            usageRepository.recentHistory().collect { history ->
                _uiState.value = HistoryUiState(
                    items = history.map { it.toHistoryItem() }
                )
            }
        }
    }

    private fun DayUsage.toHistoryItem(): HistoryItem {
        val formattedDate = runCatching {
            LocalDate.parse(date).format(
                DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())
            )
        }.getOrDefault(date)
        return HistoryItem(displayDate = formattedDate, count = count)
    }
}
