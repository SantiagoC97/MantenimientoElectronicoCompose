package com.example.mantenimientoelectronicoapp.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface OrdenesApiService {
    @GET("ordenes")
    suspend fun consultar(): List<OrdenRemota>

    @POST("ordenes")
    suspend fun crear(@Body orden: OrdenRemotaEntrada): OrdenRemota

    @PUT("ordenes/{id}")
    suspend fun actualizar(
        @Path("id") id: String,
        @Body orden: OrdenRemotaEntrada
    ): OrdenRemota

    @DELETE("ordenes/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Void>
}
