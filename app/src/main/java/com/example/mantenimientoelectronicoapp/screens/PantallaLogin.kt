package com.example.mantenimientoelectronicoapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun PantallaLogin(onEntrar: (usuario: String, clave: String) -> Boolean) {
    var usuario by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var credencialesIncorrectas by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Sistema de Mantenimiento Electrónico", style = MaterialTheme.typography.headlineSmall)
        Text("Acceso de técnicos de mantenimiento", style = MaterialTheme.typography.bodyMedium)
        Text("Inicio de sesión local de demostración", style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it; credencialesIncorrectas = false },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it; credencialesIncorrectas = false },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        if (credencialesIncorrectas) {
            Text("Usuario o contraseña incorrectos.", color = MaterialTheme.colorScheme.error)
        }
        Button(
            enabled = usuario.isNotBlank() && clave.isNotBlank(),
            onClick = { credencialesIncorrectas = !onEntrar(usuario, clave) },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        ) { Text("Ingresar") }
        Text(
            "Usuarios de prueba: tecnico1 / 1234 y tecnico2 / 1234",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}
