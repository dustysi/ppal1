package com.pouchpal.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_usage")
data class DayUsage(
    val date: String,
    val count: Int,
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
)
