package com.example.opencity.storage

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.opencity.models.Report

@Dao
interface ReportsDao {
    @Query("SELECT * FROM reports")
    suspend fun getReports(): List<Report>

    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun getReportById(id: Int): Report?

    @Update
    suspend fun updateReport(report: Report): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: Report)
}
