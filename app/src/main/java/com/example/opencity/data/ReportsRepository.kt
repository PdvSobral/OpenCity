package com.example.opencity.data

import kotlinx.coroutines.CancellationException
import com.example.opencity.models.Report
import kotlinx.coroutines.delay
import okhttp3.internal.wait
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds


sealed interface ReportsRepositoryResult<out T> {
    data class Success<T>(val value: T) : ReportsRepositoryResult<T>
    data class Failure(val error: ReportsError) : ReportsRepositoryResult<Nothing>
}
sealed interface ReportsError {
    data class NotFound(val id: Int) : ReportsError
    data class IdMismatch(val requestedId: Int, val reportId: Int) : ReportsError
    data class StorageError(val cause: Exception) : ReportsError
}


interface ReportsRepositoryInterface {
    suspend fun getReports(): ReportsRepositoryResult<List<Report>>
    suspend fun getReportById(id: Int): ReportsRepositoryResult<Report>
    suspend fun updateReportById(id: Int, updatedReport: Report): ReportsRepositoryResult<Unit>
    suspend fun createNewReport(reportObject: Report): ReportsRepositoryResult<Unit>
}


// Instead of throwing, it needs to return an Error
class ReportsRepository(
    private val reportsDao: ReportsDao
) : ReportsRepositoryInterface {
    override suspend fun getReports(): ReportsRepositoryResult<List<Report>> {
        return try { ReportsRepositoryResult.Success(reportsDao.getReports()) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { ReportsRepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun getReportById(id: Int): ReportsRepositoryResult<Report> {
        return try {
            val report = reportsDao.getReportById(id) ?: return ReportsRepositoryResult.Failure(ReportsError.NotFound(id))
            ReportsRepositoryResult.Success(report)
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { ReportsRepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun updateReportById(id: Int, updatedReport: Report): ReportsRepositoryResult<Unit> {
        if (updatedReport.id != id) {return ReportsRepositoryResult.Failure(ReportsError.IdMismatch(id, updatedReport.id)) }
        return try {
            if (reportsDao.updateReport(updatedReport) == 0) { ReportsRepositoryResult.Failure(ReportsError.NotFound(id)) }
            else { ReportsRepositoryResult.Success(Unit) }
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { ReportsRepositoryResult.Failure(ReportsError.StorageError(e)) }
    }

    override suspend fun createNewReport(reportObject: Report): ReportsRepositoryResult<Unit> {
        return try {
            reportsDao.insertReport(reportObject)
            ReportsRepositoryResult.Success(Unit)
        }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { ReportsRepositoryResult.Failure(ReportsError.StorageError(e)) }
    }
}
