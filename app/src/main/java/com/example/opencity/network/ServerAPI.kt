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

    @GET("reportes")
    suspend fun listar(@Query("freguesia") freguesia: String): List<ReporteDto>
    @POST("reportes")
    suspend fun criar(@Body reporte: NovoReporteDto): ReporteDto
    @PATCH("reportes/{id}")
    suspend fun alterarEstado(@Path("id") id: Int, @Body estado: EstadoDto): ReporteDto
    @DELETE("reportes/{id}")
    suspend fun apagar(@Path("id") id: Int): Response<Unit>
    */
}
