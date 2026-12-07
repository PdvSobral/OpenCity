package com.example.opencity.storage

import kotlinx.coroutines.CancellationException
import com.example.opencity.models.Report


sealed interface RepositoryResult<out T> {
    data class Success<T>(val value: T) : RepositoryResult<T>
    data class Failure(val error: ReportsError) : RepositoryResult<Nothing>
}
sealed interface ReportsError {
    data class NotFound(val id: Int) : ReportsError
    data class IdMismatch(val requestedId: Int, val reportId: Int) : ReportsError
    data class StorageError(val cause: Exception) : ReportsError
}


interface ReportsRepositoryInterface {
    suspend fun getReports(): RepositoryResult<List<Report>>
    suspend fun getReportById(id: Int): RepositoryResult<Report>
    suspend fun updateReportById(id: Int, updatedReport: Report): RepositoryResult<Unit>
    suspend fun createNewReport(reportObject: Report): RepositoryResult<Unit>
}


// Instead of throwing, it needs to return an Error
class ReportsRepository(
    private val reportsDao: ReportsDao
) : ReportsRepositoryInterface {
    override suspend fun getReports(): RepositoryResult<List<Report>> {
        return try { RepositoryResult.Success(reportsDao.getReports()) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { RepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun getReportById(id: Int): RepositoryResult<Report> {
        return try {
            val report = reportsDao.getReportById(id) ?: return RepositoryResult.Failure(ReportsError.NotFound(id))
            RepositoryResult.Success(report)
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { RepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun updateReportById(id: Int, updatedReport: Report): RepositoryResult<Unit> {
        if (updatedReport.id != id) {return RepositoryResult.Failure(ReportsError.IdMismatch(id, updatedReport.id)) }
        return try {
            if (reportsDao.updateReport(updatedReport) == 0) { RepositoryResult.Failure(ReportsError.NotFound(id)) }
            else { RepositoryResult.Success(Unit) }
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { RepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun createNewReport(reportObject: Report): RepositoryResult<Unit> {
        return try {
            reportsDao.insertReport(reportObject)
            RepositoryResult.Success(Unit)
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { RepositoryResult.Failure(ReportsError.StorageError(e)) }
    }
}
