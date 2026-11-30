package com.example.opencity.storage

import com.example.opencity.models.Report

// TODO: make return errors and state
interface ReportsRepositoryInterface {
    suspend fun getReports(): List<Report>
    suspend fun getReportById(id: Int): Report
    suspend fun updateReportById(id: Int, updatedReport: Report)
    suspend fun createNewReport(reportObject: Report)
}

class ReportsRepository(
    private val reportsDao: ReportsDao
) : ReportsRepositoryInterface {
    override suspend fun getReports(): List<Report> { return reportsDao.getReports() }

    override suspend fun getReportById(id: Int): Report { return reportsDao.getReportById(id) ?: throw NoSuchElementException("Report with id $id not found") }

    override suspend fun updateReportById(id: Int, updatedReport: Report) {
        require(updatedReport.id == id) { "The updated report's id must match the requested id" }
        if (reportsDao.updateReport(updatedReport) == 0) { throw NoSuchElementException("Report with id $id not found") }
    }

    override suspend fun createNewReport(reportObject: Report) { reportsDao.insertReport(reportObject) }
}
