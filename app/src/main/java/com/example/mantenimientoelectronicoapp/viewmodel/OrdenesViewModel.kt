package com.example.mantenimientoelectronicoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mantenimientoelectronicoapp.data.remote.OrdenRemota
import com.example.mantenimientoelectronicoapp.data.remote.OrdenRemotaEntrada
import com.example.mantenimientoelectronicoapp.data.remote.OrdenesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class OrdenesUiState(
    val ordenes: List<OrdenRemota> = emptyList(),
    val cargando: Boolean = false,
    val ocupada: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)

class OrdenesViewModel : ViewModel() {
    private val repositorio = OrdenesRepository()
    private val _estado = MutableStateFlow(OrdenesUiState())
    val estado: StateFlow<OrdenesUiState> = _estado

    init { recargar() }

    fun recargar() {
        if (_estado.value.ocupada || _estado.value.cargando) return
        _estado.value = _estado.value.copy(cargando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val lista = repositorio.consultar()
                _estado.value = _estado.value.copy(ordenes = lista, cargando = false)
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(cargando = false, error = describirError(e))
            }
        }
    }

    fun guardar(entrada: OrdenRemotaEntrada, id: String?) {
        if (_estado.value.ocupada || _estado.value.cargando) return
        _estado.value = _estado.value.copy(ocupada = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                if (id == null) repositorio.crear(entrada)
                else repositorio.actualizar(id, entrada)
                val lista = repositorio.consultar()
                _estado.value = _estado.value.copy(
                    ordenes = lista, ocupada = false,
                    mensaje = if (id == null) "Orden creada en MockAPI" else "Orden actualizada en MockAPI"
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(ocupada = false, error = describirError(e))
            }
        }
    }

    fun eliminar(id: String) {
        if (_estado.value.ocupada || _estado.value.cargando) return
        _estado.value = _estado.value.copy(ocupada = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                repositorio.eliminar(id)
                val lista = repositorio.consultar()
                _estado.value = _estado.value.copy(
                    ordenes = lista, ocupada = false, mensaje = "Orden eliminada de MockAPI"
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(ocupada = false, error = describirError(e))
            }
        }
    }

    private fun describirError(error: Exception): String = when (error) {
        is HttpException -> "Error del servidor: HTTP ${error.code()}"
        is IOException -> "Sin conexión o error de red. Comprueba Internet y reintenta."
        else -> error.message ?: "No se pudo completar la operación"
    }
}
