package com.example.mantenimientoelectronicoapp.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mantenimientoelectronicoapp.viewmodel.CotizacionesViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PantallaCotizador(viewModel: CotizacionesViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var precioUsd by rememberSaveable { mutableStateOf("25") }
    val contexto = LocalContext.current
    val valor = precioUsd.trim().replace(',', '.').toDoubleOrNull()
    val valido = valor != null && valor.isFinite() && valor > 0.0 && valor <= 100000000.0
    val tasa = estado.tasaCop
    val formato = NumberFormat.getNumberInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Cotizador de repuestos", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Consulta la tasa USD/COP para estimar el valor en pesos de repuestos cotizados en dólares.")
        OutlinedTextField(
            value = precioUsd,
            onValueChange = { precioUsd = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Precio del repuesto (USD)") },
            supportingText = { Text("Ejemplo: 25.50. No incluye impuestos ni transporte.") },
            isError = precioUsd.isNotBlank() && !valido,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        if (!valido) Text("Introduce un importe mayor que cero y válido.", color = MaterialTheme.colorScheme.error)
        if (estado.cargando) {
            CircularProgressIndicator()
            Text("Consultando tasa USD/COP...")
        }
        estado.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Button(onClick = { viewModel.consultar() }) { Text("Reintentar") }
        }
        if (tasa != null && tasa > 0) {
            Text("1 USD = ${formato.format(tasa)} COP", style = MaterialTheme.typography.titleMedium)
            Text("Fecha de referencia (UTC): ${estado.fechaTasa}", style = MaterialTheme.typography.bodySmall)
            if (valido) {
                val total = valor!! * tasa
                Text("Costo estimado: ${formato.format(total)} COP", style = MaterialTheme.typography.titleLarge)
            }
            OutlinedButton(enabled = !estado.cargando, onClick = { viewModel.consultar() }) {
                Text("Actualizar tasa")
            }
        }
        Text("Estimación orientativa, no es una cotización comercial definitiva.", style = MaterialTheme.typography.bodySmall)
        Text("Fuente: ExchangeRate-API (servicio externo independiente de MockAPI).", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = {
            contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.exchangerate-api.com")))
        }) { Text("Información del proveedor") }
    }
}
