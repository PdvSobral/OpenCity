package com.example.opencity.data

import com.example.opencity.models.api.ServerStatus
import com.example.opencity.network.ServerAPI

interface ServerRepositoryInterface {
    suspend fun getServerInfo(): ServerStatus
}

class ServerRepository(
    private val serverApiService: ServerAPI
) : ServerRepositoryInterface {
    override suspend fun getServerInfo(): ServerStatus { return serverApiService.getStatus() }
}
