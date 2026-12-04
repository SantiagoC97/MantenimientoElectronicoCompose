package com.example.mantenimientoelectronicoapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

/** Respuesta real de ExchangeRate-API: independiente de MockAPI. */
data class RespuestaDivisas(
    val result: String?,
    @SerializedName("base_code") val baseCode: String?,
    val rates: Map<String, Double>?,
    @SerializedName("time_last_update_utc") val ultimaActualizacion: String?
)

interface DivisasApiService {
    @GET("v6/latest/USD")
    suspend fun consultarUsd(): RespuestaDivisas
}
