package com.example.mantenimientoelectronicoapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class OrdenesRepository {
    private val api: OrdenesApiService = Retrofit.Builder()
        // El proyecto tiene el prefijo /ordenes y el recurso se llama ordenes.
        .baseUrl("https://6b12e0a7346a7b14ea757746.mockapi.io/ordenes/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OrdenesApiService::class.java)

    suspend fun consultar(): List<OrdenRemota> = api.consultar()
    suspend fun crear(entrada: OrdenRemotaEntrada): OrdenRemota = api.crear(entrada)
    suspend fun actualizar(id: String, entrada: OrdenRemotaEntrada): OrdenRemota =
        api.actualizar(id, entrada)

    suspend fun eliminar(id: String) {
        val respuesta = api.eliminar(id)
        if (!respuesta.isSuccessful) error("El servidor rechazó la eliminación: HTTP ${respuesta.code()}")
    }
}
