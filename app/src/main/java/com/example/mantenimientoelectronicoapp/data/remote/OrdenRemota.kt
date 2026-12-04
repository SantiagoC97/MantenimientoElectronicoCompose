package com.example.mantenimientoelectronicoapp.data.remote

// Identificador generado por MockAPI, independiente del ID Long de Room.
data class OrdenRemota(
    val id: String,
    val equipo: String,
    val problema: String,
    val tipoMantenimiento: String,
    val estado: String,
    val prioridad: String,
    val usuarioId: String
)

data class OrdenRemotaEntrada(
    val equipo: String,
    val problema: String,
    val tipoMantenimiento: String,
    val estado: String,
    val prioridad: String,
    val usuarioId: String
)
