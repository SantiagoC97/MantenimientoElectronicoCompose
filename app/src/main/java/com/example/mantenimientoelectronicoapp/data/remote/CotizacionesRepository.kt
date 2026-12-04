package com.example.mantenimientoelectronicoapp.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Segunda API completamente independiente de la API de órdenes de MockAPI. */
class CotizacionesRepository {
    private val servicio: DivisasApiService = Retrofit.Builder()
        .baseUrl("https://open.er-api.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DivisasApiService::class.java)

    suspend fun obtenerTasaUsdCop(): Pair<Double, String> {
        val respuesta = servicio.consultarUsd()
        if (respuesta.result != "success" || respuesta.baseCode != "USD") {
            error("La API devolvió una respuesta inesperada.")
        }
        val tasa = respuesta.rates?.get("COP")
        if (tasa == null || !tasa.isFinite() || tasa <= 0.0) {
            error("La API no devolvió una tasa COP válida.")
        }
        return tasa to (respuesta.ultimaActualizacion ?: "Fecha no disponible")
    }
}
