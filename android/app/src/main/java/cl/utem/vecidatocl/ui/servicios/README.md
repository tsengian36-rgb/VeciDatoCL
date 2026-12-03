# ui/servicios — Carril 3 (Ian Tseng)

Segunda mitad del flujo Android: **crear solicitud** y **ver su estado**.

```
ui/servicios/
├── CrearServicioActivity      C1 · formulario (recibe EXTRA_PRESTADOR_ID / EXTRA_PRESTADOR_NOMBRE)
├── CrearServicioViewModel        validación, Idempotency-Key, sobrevive a la rotación
├── DetalleServicioActivity    C2 · badge de estado, fecha UTC, «Actualizar estado», «Cancelar»
├── DetalleServicioViewModel      GET /v1/servicios/{id}, detecta cambio solicitado → aceptado
├── MisServiciosActivity          lista local de solicitudes creadas en este teléfono
├── MisServiciosAdapter
├── DemoServiciosActivity         laboratorio para probar el carril sin Login/Perfil
├── EstadoUi · Recurso · Evento   helpers de UI
└── data/
    ├── ServiciosRepository       contrato único para las pantallas
    ├── MockServiciosRepo         USE_MOCK = true  (MockServiciosStore = reglas en memoria)
    ├── ApiServiciosRepo          USE_MOCK = false (Retrofit + JWT + manejo de errores)
    ├── ServiciosRepoProvider     elige mock o real según BuildConfig
    ├── ServiciosApi              rutas Retrofit del contrato
    ├── Servicio · CrearServicioRequest · ItemCatalogo · EstadoServicio   DTOs (Tabla B4)
    ├── ApiError · ApiErrorParser errores HTTP → mensajes en español
    ├── ValidadorSolicitud        reglas del formulario (3–500 caracteres)
    ├── SesionServicios · JwtUtil lectura del token de la sesión
    ├── FormatoFecha              UTC del servidor + hora de Chile
    ├── ServiciosLocales          ids guardados para «Mis servicios»
    └── DatosDemo                 oficios, sectores y cuentas simuladas
```

Pruebas unitarias (JVM, sin emulador): `./gradlew testDebugUnitTest` → 28 pruebas en `app/src/test/.../ui/servicios/data/`.
