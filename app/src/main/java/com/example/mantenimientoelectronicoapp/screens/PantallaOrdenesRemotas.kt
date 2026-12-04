package com.example.mantenimientoelectronicoapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mantenimientoelectronicoapp.data.remote.OrdenRemota
import com.example.mantenimientoelectronicoapp.data.remote.OrdenRemotaEntrada
import com.example.mantenimientoelectronicoapp.viewmodel.OrdenesViewModel

@Composable
fun PantallaOrdenesRemotas(
    usuarioId: String,
    onAbrirCotizador: () -> Unit,
    viewModel: OrdenesViewModel = viewModel(key = "nube_$usuarioId")
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var idEditar by rememberSaveable { mutableStateOf<String?>(null) }
    var equipo by rememberSaveable { mutableStateOf("") }
    var problema by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("Correctivo") }
    var prioridad by rememberSaveable { mutableStateOf("Media") }
    var estadoOrden by rememberSaveable { mutableStateOf("Pendiente") }
    var idEliminar by rememberSaveable { mutableStateOf<String?>(null) }

    // Solo se muestran órdenes correspondientes al técnico activo.
    val ordenesDelUsuario = estado.ordenes.filter { it.usuarioId == usuarioId }

    fun limpiarFormulario() {
        idEditar = null
        equipo = ""
        problema = ""
        tipo = "Correctivo"
        prioridad = "Media"
        estadoOrden = "Pendiente"
    }

    fun editar(orden: OrdenRemota) {
        idEditar = orden.id
        equipo = orden.equipo
        problema = orden.problema
        tipo = orden.tipoMantenimiento
        prioridad = orden.prioridad
        estadoOrden = orden.estado
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Órdenes en la nube", style = MaterialTheme.typography.headlineSmall)
                Text("MockAPI · datos remotos, independientes de Room")
                Text("Técnico activo: $usuarioId", style = MaterialTheme.typography.labelSmall)
                OutlinedButton(onClick = onAbrirCotizador) { Text("Cotizar repuestos (USD → COP)") }
                OutlinedTextField(
                    value = equipo, onValueChange = { equipo = it },
                    label = { Text("Equipo *") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = problema, onValueChange = { problema = it },
                    label = { Text("Descripción del problema *") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Tipo de mantenimiento")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Correctivo", "Preventivo").forEach { opcion ->
                        FilterChip(
                            selected = tipo == opcion,
                            onClick = { tipo = opcion },
                            label = { Text(opcion) }
                        )
                    }
                }
                Text("Prioridad")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Baja", "Media", "Alta").forEach { opcion ->
                        FilterChip(
                            selected = prioridad == opcion,
                            onClick = { prioridad = opcion },
                            label = { Text(opcion) }
                        )
                    }
                }
                Text("Estado")
                listOf("Pendiente", "En diagnóstico", "En reparación", "Finalizado")
                    .chunked(2).forEach { grupo ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            grupo.forEach { opcion ->
                                FilterChip(
                                    selected = estadoOrden == opcion,
                                    onClick = { estadoOrden = opcion },
                                    label = { Text(opcion) }
                                )
                            }
                        }
                    }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !estado.ocupada && !estado.cargando &&
                            equipo.isNotBlank() && problema.isNotBlank(),
                        onClick = {
                            viewModel.guardar(
                                OrdenRemotaEntrada(
                                    equipo = equipo.trim(),
                                    problema = problema.trim(),
                                    tipoMantenimiento = tipo,
                                    estado = estadoOrden,
                                    prioridad = prioridad,
                                    usuarioId = usuarioId
                                ),
                                idEditar
                            )
                        }
                    ) { Text(if (idEditar == null) "Crear en nube" else "Guardar edición") }
                    OutlinedButton(onClick = { limpiarFormulario() }) { Text("Limpiar") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        enabled = !estado.cargando && !estado.ocupada,
                        onClick = { viewModel.recargar() }
                    ) { Text("Actualizar lista") }
                    if (estado.cargando || estado.ocupada) CircularProgressIndicator()
                }
                estado.error?.let { mensaje ->
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.recargar() }) { Text("Reintentar") }
                }
                estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                if (!estado.cargando && ordenesDelUsuario.isEmpty() && estado.error == null) {
                    Text("No hay órdenes remotas registradas todavía.")
                }
                Text("Registros del servidor: ${ordenesDelUsuario.size}")
            }
        }

        items(ordenesDelUsuario, key = { it.id }) { orden ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("#${orden.id} · ${orden.equipo}", style = MaterialTheme.typography.titleMedium)
                    Text(orden.problema)
                    Text("${orden.tipoMantenimiento} · ${orden.prioridad} · ${orden.estado}")
                    Text("Usuario: ${orden.usuarioId}", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(enabled = !estado.ocupada, onClick = { editar(orden) }) {
                            Text("Editar")
                        }
                        TextButton(enabled = !estado.ocupada, onClick = { idEliminar = orden.id }) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (idEliminar != null) {
        AlertDialog(
            onDismissRequest = { idEliminar = null },
            title = { Text("Eliminar orden remota") },
            text = { Text("Esta orden se eliminará del servidor MockAPI. ¿Confirmas?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = idEliminar
                    idEliminar = null
                    if (id != null) viewModel.eliminar(id)
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { idEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}
