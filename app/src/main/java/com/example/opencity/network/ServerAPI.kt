package com.example.opencity.network;

import com.example.opencity.models.api.ServerStatus
import com.example.opencity.models.Report;

import retrofit2.http.GET;

interface ServerAPI {
    @GET("status/")
    suspend fun getStatus(): ServerStatus

    @GET("server_public_key/")
    suspend fun getPublicKey(): String

    @GET("reports/")
    suspend fun getReports(): List<Report>

    /* Exemplo da stora
    @GET("products/category/{category}")
    suspend fun getClothes(@Path("category") category: String): List<ClothingModel>
    */
}
