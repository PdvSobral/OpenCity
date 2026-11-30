package com.example.opencity.storage

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.opencity.models.Report

@Database(
    entities = [Report::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reportsDao(): ReportsDao
}
