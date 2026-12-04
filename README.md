# Sistema de Mantenimiento Electrónico — Proyecto final (tercer corte)

Aplicación académica de Android desarrollada en **Kotlin** y **Jetpack Compose**, evolución del proyecto realizado en los dos primeros cortes de Desarrollo de Aplicativos Móviles.

## Problema y propuesta de valor

El control manual o disperso de equipos y solicitudes dificulta localizar información, seguir el estado de una intervención y recuperar evidencia técnica. La aplicación reúne **registro de equipos, historial de mantenimientos, órdenes remotas, cotización de repuestos y fotografías** en una interfaz móvil.

## Funcionalidades verificadas

1. **Gestión local con Room.** Registro, consulta, edición, avance de estados y eliminación de mantenimientos; registro y eliminación de equipos; búsqueda, indicadores e historial por equipo. Los datos permanecen al cerrar y reabrir la aplicación.
2. **API propia con CRUD remoto.** La sección **Nube** utiliza **Retrofit** contra un recurso de MockAPI y permite **GET, POST, PUT y DELETE** reales. Los cambios se comprobaron también en el servidor.
3. **Inicio y cierre de sesión académicos.** Dos técnicos de prueba acceden a sus propias órdenes remotas. Al cerrar sesión se limpia la navegación de ese usuario. Los equipos y mantenimientos locales de Room son **datos compartidos del negocio**, no datos separados por técnico.
4. **Segunda API independiente.** Cotizador de repuestos con **ExchangeRate-API**, que obtiene la tasa de cambio USD/COP y la fecha de actualización. Ofrece validación del importe, estado de carga, manejo de errores y reintento.
5. **Sensor con propósito.** El acelerómetro avisa cuando el teléfono se mueve y habilita la captura cuando se estabiliza. Gestiona la disponibilidad y el ciclo de vida del sensor.
6. **Cámara y fotografía recuperable.** En **Fotos**, se elige un mantenimiento local, se toma una imagen mediante la aplicación de cámara del dispositivo y se guarda en almacenamiento interno privado. La asociación entre ID local y nombre del archivo se conserva mediante preferencias locales; la fotografía se recupera tras reiniciar la aplicación.
7. **Robustez.** Formularios validados, mensajes por fallos de conexión y reintentos en la segunda API, prevención básica de envíos duplicados en el CRUD, comprobación de sensor, gestión de cancelación de la captura y preservación de los datos locales.

## Tecnologías y organización

- Kotlin; Jetpack Compose; Material 3; Navigation Compose.
- Arquitectura **MVVM** con **ViewModels**, **Repositories**, corrutinas y `Flow`/`StateFlow`.
- **Room**: `EquipoEntity` y `MantenimientoEntity` relacionadas por `equipoId`, con DAOs y `MantenimientoDatabase`.
- **Retrofit** con `converter-gson` para ambas APIs.
- **SensorManager** / `TYPE_ACCELEROMETER` para detectar movimiento.
- **ActivityResultContracts.TakePicture**, `FileProvider`, `filesDir/evidencias` y `SharedPreferences` para fotografías locales recuperables.

### Diferencia entre información local y remota

| Área | Almacenamiento | Propósito |
| --- | --- | --- |
| Equipos, solicitudes, estados e historial | Room del dispositivo | Trabajo local compartido del negocio |
| Órdenes de la pestaña Nube | MockAPI | CRUD remoto, asociado al `usuarioId` del técnico activo |
| Cotizador USD/COP | ExchangeRate-API | Consulta GET externa de tasa de cambio |
| Fotografías de mantenimientos locales | Archivos internos y preferencias locales | Evidencia recuperable vinculada al ID local |

**No hay sincronización automática entre Room y MockAPI**, porque no es un requisito del proyecto.

## APIs utilizadas

### API principal — MockAPI

- Proyecto académico de mantenimiento electrónico.
- URL base: `https://6b12e0a7346a7b14ea757746.mockapi.io/ordenes/`
- Recurso: `ordenes`
- Endpoint GET: `https://6b12e0a7346a7b14ea757746.mockapi.io/ordenes/ordenes`
- Métodos: `GET /ordenes`, `POST /ordenes`, `PUT /ordenes/{id}`, `DELETE /ordenes/{id}` relativos a la URL base.
- Campos: `id`, `equipo`, `problema`, `tipoMantenimiento`, `estado`, `prioridad`, `usuarioId`.

El servicio es **académico y públicamente accesible**; no se debe almacenar información personal real. La separación por `usuarioId` se realiza a nivel de aplicación y **no reemplaza la autorización de un servidor de producción**.

### Segunda API — ExchangeRate-API

- URL: `https://open.er-api.com/v6/latest/USD`
- Se consulta la tasa COP y su fecha de actualización.
- Utilidad: estimación en pesos colombianos de repuestos cotizados en dólares.
- El cálculo **no contempla** envío, impuestos ni costos de instalación.

## Usuarios de prueba

| Usuario | Contraseña | Datos que se separan |
| --- | --- | --- |
| `tecnico1` | `1234` | Sus órdenes remotas en Nube |
| `tecnico2` | `1234` | Sus órdenes remotas en Nube |

El login es una **demostración local**, no un sistema seguro de autenticación productiva ni utiliza JWT.

## Instrucciones para probar

### A. Inicio de sesión y separación de usuarios

1. Instale el APK en un teléfono Android y abra la aplicación.
2. Entre con `tecnico1 / 1234`; abra **Nube**.
3. Cree una orden y confirme su aparición en MockAPI.
4. Cierre sesión e ingrese con `tecnico2 / 1234`; compruebe que no se muestra la orden anterior.
5. Cree una orden diferente, vuelva a `tecnico1` y confirme que recupera únicamente sus órdenes.

### B. CRUD remoto

1. En **Nube**, use **Consultar** (GET).
2. Cree una orden (POST) y verifique el recurso en MockAPI.
3. Edite una orden (PUT) y verifique los cambios remotos.
4. Elimine una orden (DELETE) y compruebe que desaparece también del servidor.

### C. Room local

1. En **Equipos**, registre un equipo o genere datos de prueba.
2. En **Registrar**, cree un mantenimiento asociado.
3. En **Solicitudes**, búsquelo, edítelo y avance su estado.
4. Desde **Equipos**, consulte el historial y pruebe la eliminación con confirmación.
5. Cierre por completo la aplicación y vuelva a abrirla para comprobar la persistencia.

### D. Cotizador y prueba sin Internet

1. Entre a **Nube → Cotizar repuestos (USD → COP)**.
2. Consulte la tasa y cotice un valor positivo, por ejemplo 25 USD.
3. Desactive Internet y solicite una actualización; debe mostrarse un error controlado.
4. Reactive Internet, pulse **Reintentar** y confirme que recupera la información.

### E. Sensor y fotografía

1. Utilice un dispositivo Android físico con acelerómetro y cámara.
2. Abra **Fotos** y seleccione un mantenimiento **local** existente.
3. Mueva suavemente el teléfono y observe la advertencia y el bloqueo de captura.
4. Estabilice el teléfono; capture una fotografía y confirme la captura.
5. Compruebe que la imagen corresponde al mantenimiento seleccionado.
6. Cierre completamente la aplicación, reiníciela, inicie sesión y consulte la misma fotografía.

## Requisitos para ejecutar

- Dispositivo Android compatible con el `minSdk` configurado en el proyecto.
- Internet para Nube y Cotizador; Room y las fotografías son locales.
- Cámara y preferiblemente acelerómetro para la demostración física.
- Para modificar el proyecto: Android Studio y las versiones de Gradle/Kotlin especificadas en los archivos del repositorio.
- El APK final se genera desde **Build → Build APK(s)** / **Generate APK(s)** y se encuentra habitualmente en `app/build/outputs/apk/debug/app-debug.apk`.

## Límites y notas de evaluación

- Las credenciales son de demostración. No usar datos personales o secretos en MockAPI.
- Los equipos y mantenimientos locales no están separados entre usuarios; la separación exigida se demuestra con las **órdenes remotas**.
- La persistencia de fotos utiliza el almacenamiento privado del dispositivo, no una carga a la API.
- La captura puede quedar habilitada si el dispositivo no dispone de acelerómetro, mostrando una advertencia.
- La aplicación no se presenta como un instrumento de medición eléctrica; el sensor comprueba movimiento del **teléfono**.
- No se exige funcionamiento completamente offline ni pruebas automatizadas; la aplicación maneja los fallos de conectividad de sus servicios cuando corresponde.

## Presentación

El archivo `Pitch_Proyecto_Final_MantenimientoElectronico.pptx` contiene la presentación de seis diapositivas. Las acciones se deben demostrar **en vivo** en el teléfono o emulador durante el pitch de máximo cinco minutos.
