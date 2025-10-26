package com.pouchpal.app.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class UsageRepository(
    private val dayUsageDao: DayUsageDao,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val dateProvider: () -> LocalDate = {
        LocalDate.now(ZoneId.systemDefault())
    },
) {

    fun getToday(): Flow<DayUsage> = flow {
        val today = currentDateString()
        ensureTodayExists(today)
        emitAll(dayUsageDao.getByDate(today).filterNotNull())
    }

    suspend fun incrementToday() {
        withContext(dispatcher) {
            val today = currentDateString()
            val current = ensureTodayExists(today)
            val updated = current.copy(count = current.count + 1)
            dayUsageDao.upsert(updated)
        }
    }

    suspend fun decrementToday() {
        withContext(dispatcher) {
            val today = currentDateString()
            val current = ensureTodayExists(today)
            if (current.count > 0) {
                val updated = current.copy(count = current.count - 1)
                dayUsageDao.upsert(updated)
            }
        }
    }

    suspend fun setTodayToZero() {
        withContext(dispatcher) {
            val today = currentDateString()
            val current = ensureTodayExists(today)
            if (current.count != 0) {
                dayUsageDao.upsert(current.copy(count = 0))
            }
        }
    }

    fun recentHistory(): Flow<List<DayUsage>> = dayUsageDao.getRecent(limit = 14)

    private suspend fun ensureTodayExists(date: String): DayUsage {
        val existing = dayUsageDao.getByDateOnce(date)
        return if (existing == null) {
            val created = DayUsage(date = date, count = 0)
            dayUsageDao.upsert(created)
            created
        } else {
            existing
        }
    }

    private fun currentDateString(): String = dateProvider().format(DateTimeFormatter.ISO_DATE)
}
