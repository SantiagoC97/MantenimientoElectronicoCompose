package com.example.mantenimientoelectronicoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mantenimientoelectronicoapp.data.remote.CotizacionesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoCotizador(
    val cargando: Boolean = false,
    val tasaCop: Double? = null,
    val fechaTasa: String = "",
    val error: String? = null
)

class CotizacionesViewModel : ViewModel() {
    private val repositorio = CotizacionesRepository()
    private val _estado = MutableStateFlow(EstadoCotizador())
    val estado: StateFlow<EstadoCotizador> = _estado.asStateFlow()

    init { consultar() }

    fun consultar() {
        if (_estado.value.cargando) return
        _estado.value = _estado.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val (tasa, fecha) = repositorio.obtenerTasaUsdCop()
                _estado.value = EstadoCotizador(tasaCop = tasa, fechaTasa = fecha)
            } catch (_: Exception) {
                _estado.value = EstadoCotizador(
                    error = "No fue posible consultar la tasa. Comprueba Internet y vuelve a intentar."
                )
            }
        }
    }
}
