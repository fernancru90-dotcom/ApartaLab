# ApartaLab — contexto del proyecto

App Android para apartar laboratorios, proyectores y canchas de una escuela.
Kotlin, Jetpack Compose, Material 3, MVVM, Room local (sin internet). Paquete `com.apartalab`.
Todo en español con buena ortografía (textos visibles y comentarios).

## Forma de trabajo
- El usuario planea cada parte en otro chat y pega aquí las instrucciones.
- Quiere reportes breves en español, en texto plano, para copiarlos de vuelta.
- No avanzar a la siguiente parte sin que lo pida. No cambiar versiones de Gradle.
- Verificar siempre con `.\gradlew.bat assembleDebug` y `.\gradlew.bat testDebugUnitTest`.
  (JAVA_HOME ya apunta a un JBR 21; si faltara: `C:\Program Files\Android\Android Studio\jbr`.)

## Versiones
AGP 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28, Gradle 8.11.1, Compose BOM 2024.12.01 (Material 3 1.3.1),
Navigation Compose 2.8.5, Room 2.6.1, Lifecycle 2.8.7. compileSdk/targetSdk 35, minSdk 26, Java 11.

## Estado (al 30 de noviembre de 2026)
- Parte 1 TERMINADA: tema (`ui/theme`, `values-night`), ícono adaptable con monocromo, splash del sistema
  (`Theme.ApartaLab.Splash` + `installSplashScreen()`), pantalla de marca (`ui/marca/PantallaMarca.kt`).
- Parte 2 TERMINADA: capa de datos.
  - `data/model`: TipoRecurso, Recurso, EstadoReserva, Reserva, ReservaConRecurso.
  - `data/local`: Converters, RecursoDao, ReservaDao (clase abstracta; `insertarSiNoHayEmpalme` con @Transaction),
    ApartaLabDatabase (v1, exportSchema = true, esquema en `app/schemas`), DatosEjemplo.
  - `domain/ValidadorReserva.kt` (ResultadoValidacion), `data/repository/ReservasRepository.kt` (+ ResultadoReserva)
    y `ReservasRepositoryRoom.kt`.
  - `ApartaLabApplication.kt` (registrada en el manifiesto): `(context.applicationContext as ApartaLabApplication).repositorio`.
- Parte 3 TERMINADA: ViewModels, pantallas y navegación.
  - `ui/AppViewModelFactory.kt` (una fábrica con un initializer por ViewModel, APPLICATION_KEY, createSavedStateHandle).
  - `ui/catalogo` (CatalogoViewModel + CatalogoPantalla), `ui/reserva` (NuevaReservaViewModel + NuevaReservaPantalla),
    `ui/misreservas` (MisReservasViewModel + MisReservasPantalla), `ui/privacidad/PrivacidadPantalla.kt`.
  - `ui/navegacion/Destino.kt` (rutas: catalogo, mis_reservas, privacidad, nueva_reserva/{recursoId}) y
    `NavegacionApartaLab.kt` (NavHost + `navegarADestinoPrincipal` con saveState/restoreState).
  - `ui/comun/Formatos.kt`: fechas "martes, 1 de diciembre de 2026", horas "10:00 a. m.", conversión UTC del DatePicker.
  - `ApartaLabApp.kt`: único Scaffold raíz (TopAppBar, NavigationBar, SnackbarHost, NavHost).
  - `MainActivity.kt`: PantallaMarca 1.5 s y luego ApartaLabApp(); fuerza es-MX en attachBaseContext.
  - Pruebas: ValidadorReservaTest (8), MisReservasTest (3).
- Parte 4: PENDIENTE (todavía no hay instrucciones).

## Decisiones importantes
- "Próximas" = reservas activas cuya hora de FIN aún no llega (las que están en curso cuentan como próximas).
  Las activas ya terminadas se muestran en Historial como "Finalizada". Un reloj de 1 minuto actualiza la separación.
- Empalme: [inicio, fin) — se permite empezar justo cuando otra termina. Las canceladas no bloquean.
- La matrícula se guarda en mayúsculas y sin espacios.
- Textos visibles escritos en el código Kotlin (no en strings.xml), salvo app_name, lema y descripcion_logo.
