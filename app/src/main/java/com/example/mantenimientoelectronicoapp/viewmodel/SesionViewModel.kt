package com.example.mantenimientoelectronicoapp.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Acceso local académico: no es un mecanismo de autenticación de producción. */
class SesionViewModel : ViewModel() {
    private val _usuarioActivo = MutableStateFlow<String?>(null)
    val usuarioActivo: StateFlow<String?> = _usuarioActivo.asStateFlow()

    fun iniciarSesion(usuario: String, clave: String): Boolean {
        val identificador = usuario.trim().lowercase(Locale.ROOT)
        val valido = when (identificador) {
            "tecnico1", "tecnico2" -> clave == "1234"
            else -> false
        }
        if (valido) _usuarioActivo.value = identificador
        return valido
    }

    fun cerrarSesion() {
        _usuarioActivo.value = null
    }
}
