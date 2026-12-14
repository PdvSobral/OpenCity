package com.example.opencity.data

import com.example.opencity.models.api.ServerStatus
import com.example.opencity.network.ServerAPI
import retrofit2.HttpException
import kotlinx.coroutines.CancellationException
import java.io.IOException

sealed interface ServerRepositoryResult<out T> {
    data class Success<T>(val value: T) : ServerRepositoryResult<T>
    data class Failure(val error: ServerError) : ServerRepositoryResult<Nothing>
}
sealed interface ServerError {
    data class HttpError(val code: Int, val message: String?) : ServerError
    data class NetworkError(val cause: IOException) : ServerError
    data class UnexpectedError(val cause: Exception) : ServerError
}


interface ServerRepositoryInterface {
    suspend fun getServerInfo(): ServerRepositoryResult<ServerStatus>
}

class ServerRepository(
    private val serverApiService: ServerAPI
) : ServerRepositoryInterface {
    override suspend fun getServerInfo(): ServerRepositoryResult<ServerStatus> {
        return try {
            val status = serverApiService.getStatus()
            ServerRepositoryResult.Success(status)
        } catch (e: CancellationException) { throw e } // Preserve coroutine cancellation rather than turning it into a failure.
        catch (e: HttpException) { ServerRepositoryResult.Failure(ServerError.HttpError(code = e.code(), message = e.message())) }
        catch (e: IOException) { ServerRepositoryResult.Failure(ServerError.NetworkError(e)) }
        catch (e: Exception) { ServerRepositoryResult.Failure(ServerError.UnexpectedError(e)) }
    }
}
