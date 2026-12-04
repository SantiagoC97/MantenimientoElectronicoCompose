package com.example.mantenimientoelectronicoapp.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mantenimientoelectronicoapp.data.EvidenciasLocales
import com.example.mantenimientoelectronicoapp.data.local.EquipoEntity
import com.example.mantenimientoelectronicoapp.data.local.MantenimientoEntity
import java.io.File
import kotlin.math.sqrt

@Composable
fun PantallaEvidencias(
    equipos: List<EquipoEntity>,
    mantenimientos: List<MantenimientoEntity>
) {
    val contexto = LocalContext.current
    val repositorio = remember(contexto) { EvidenciasLocales(contexto) }
    val gestorSensores = remember(contexto) {
        contexto.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val acelerometro = remember(gestorSensores) {
        gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val cicloVida = LocalLifecycleOwner.current.lifecycle

    var sensorOperativo by remember { mutableStateOf(acelerometro != null) }
    var primeraLectura by remember { mutableStateOf(false) }
    var telefonoEstable by remember { mutableStateOf(true) }
    var mensaje by remember { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf("") }
    var idElegido by rememberSaveable { mutableStateOf(0L) }
    var versionFoto by remember { mutableIntStateOf(0) }
    var idPendiente by rememberSaveable { mutableStateOf<Long?>(null) }
    var nombrePendiente by rememberSaveable { mutableStateOf<String?>(null) }
    var capturando by rememberSaveable { mutableStateOf(false) }

    // El acelerómetro no se mantiene encendido fuera de esta pantalla.
    DisposableEffect(cicloVida, gestorSensores, acelerometro) {
        var anterior: FloatArray? = null
        var ultimoMovimiento = 0L
        val escucha = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val previo = anterior
                anterior = floatArrayOf(x, y, z)
                primeraLectura = true
                if (previo != null) {
                    val dx = x - previo[0]
                    val dy = y - previo[1]
                    val dz = z - previo[2]
                    val variacion = sqrt((dx * dx + dy * dy + dz * dz).toDouble())
                    if (variacion > 1.4) ultimoMovimiento = SystemClock.elapsedRealtime()
                }
                telefonoEstable = SystemClock.elapsedRealtime() - ultimoMovimiento >= 850L
            }
        }
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> {
                    anterior = null
                    primeraLectura = false
                    if (acelerometro != null) {
                        sensorOperativo = gestorSensores.registerListener(
                            escucha, acelerometro, SensorManager.SENSOR_DELAY_NORMAL
                        )
                    }
                }
                Lifecycle.Event.ON_PAUSE -> gestorSensores.unregisterListener(escucha)
                else -> Unit
            }
        }
        cicloVida.addObserver(observador)
        if (cicloVida.currentState.isAtLeast(Lifecycle.State.RESUMED) && acelerometro != null) {
            sensorOperativo = gestorSensores.registerListener(
                escucha, acelerometro, SensorManager.SENSOR_DELAY_NORMAL
            )
        }
        onDispose {
            gestorSensores.unregisterListener(escucha)
            cicloVida.removeObserver(observador)
        }
    }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito ->
        val id = idPendiente
        val archivo = nombrePendiente?.let {
            File(File(contexto.filesDir, "evidencias"), it)
        }
        if (exito && id != null && archivo != null && repositorio.guardar(id, archivo)) {
            versionFoto++
            mensaje = "Fotografía guardada y vinculada al mantenimiento MT-$id"
        } else {
            archivo?.delete()
            mensaje = if (exito) "No se pudo guardar la fotografía" else "Captura cancelada"
        }
        idPendiente = null
        nombrePendiente = null
        capturando = false
    }

    val mantenimientoActual = mantenimientos.firstOrNull { it.id == idElegido }
        ?: mantenimientos.firstOrNull()
    val equipoActual = equipos.firstOrNull { it.id == mantenimientoActual?.equipoId }
    val foto = remember(mantenimientoActual?.id, versionFoto) {
        mantenimientoActual?.let { repositorio.obtener(it.id) }
    }
    val imagen = remember(foto?.absolutePath, versionFoto) {
        foto?.let { archivo ->
            try {
                val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(archivo.absolutePath, medidas)
                var muestra = 1
                while (medidas.outWidth / muestra > 1300 || medidas.outHeight / muestra > 1300) {
                    muestra *= 2
                }
                BitmapFactory.decodeFile(
                    archivo.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = muestra }
                )?.asImageBitmap()
            } catch (_: Exception) { null }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Evidencia fotográfica", style = MaterialTheme.typography.headlineSmall)
        Text("Selecciona un mantenimiento local y fotografía su estado.")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Comprobación de estabilidad", style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        !sensorOperativo -> "Acelerómetro no disponible. Puedes capturar sin esta comprobación."
                        !primeraLectura -> "Leyendo el acelerómetro..."
                        telefonoEstable -> "Teléfono estable: captura habilitada."
                        else -> "Movimiento detectado: estabiliza el teléfono antes de fotografiar."
                    },
                    color = if (sensorOperativo && primeraLectura && !telefonoEstable)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (mantenimientos.isEmpty()) {
            Text("No hay mantenimientos locales. Crea uno en Registrar o genera datos de prueba.")
        } else {
            Text("Mantenimiento elegido", style = MaterialTheme.typography.titleMedium)
            Text("MT-${mantenimientoActual?.id}: ${equipoActual?.nombre ?: "Equipo no disponible"}")
            Text(mantenimientoActual?.problema.orEmpty())

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = mantenimientoActual != null && !capturando &&
                    (!sensorOperativo || (primeraLectura && telefonoEstable)),
                onClick = {
                    val id = mantenimientoActual?.id ?: return@Button
                    var destino: File? = null
                    try {
                        destino = repositorio.crearDestino(id)
                        val uri = FileProvider.getUriForFile(
                            contexto,
                            "${contexto.packageName}.fileprovider",
                            destino
                        )
                        idPendiente = id
                        nombrePendiente = destino.name
                        capturando = true
                        lanzador.launch(uri)
                    } catch (error: Exception) {
                        destino?.delete()
                        idPendiente = null
                        nombrePendiente = null
                        capturando = false
                        mensaje = "No se pudo abrir la cámara: ${error.localizedMessage ?: "error"}"
                    }
                }
            ) { Text("Capturar fotografía") }

            if (imagen != null) {
                Image(
                    bitmap = imagen,
                    contentDescription = "Fotografía guardada del mantenimiento MT-${mantenimientoActual?.id}",
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    contentScale = ContentScale.Fit
                )
                Text("Fotografía recuperada del almacenamiento interno.")
            } else {
                Text("Este mantenimiento todavía no tiene fotografía guardada.")
            }

            if (mensaje.isNotBlank()) Text(mensaje)
            HorizontalDivider()
            OutlinedTextField(
                value = filtro,
                onValueChange = { filtro = it },
                label = { Text("Buscar equipo o problema") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            val opciones = mantenimientos.filter { mt ->
                val equipo = equipos.firstOrNull { it.id == mt.equipoId }
                filtro.isBlank() || equipo?.nombre.orEmpty().contains(filtro, true) ||
                    mt.problema.contains(filtro, true) || "MT-${mt.id}".contains(filtro, true)
            }.take(40)
            Text("Seleccionar otro mantenimiento (${opciones.size} resultados mostrados)")
            opciones.forEach { mt ->
                val equipo = equipos.firstOrNull { it.id == mt.equipoId }
                TextButton(
                    onClick = { idElegido = mt.id; mensaje = "" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("MT-${mt.id} · ${equipo?.nombre ?: "Equipo"} · ${mt.problema.take(30)}")
                }
                HorizontalDivider()
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
