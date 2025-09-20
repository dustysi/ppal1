package com.pouchpal.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DayUsage::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dayUsageDao(): DayUsageDao
}
