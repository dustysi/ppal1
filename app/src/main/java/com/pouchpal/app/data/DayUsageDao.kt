package com.pouchpal.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DayUsageDao {
    @Query("SELECT * FROM day_usage WHERE date = :date LIMIT 1")
    fun getByDate(date: String): Flow<DayUsage?>

    @Query("SELECT * FROM day_usage WHERE date = :date LIMIT 1")
    suspend fun getByDateOnce(date: String): DayUsage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(day: DayUsage)

    @Query("SELECT * FROM day_usage ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int = 14): Flow<List<DayUsage>>
}
