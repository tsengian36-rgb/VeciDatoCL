# Ensamble del 10 de diciembre (C4 · lidera Ian)

Objetivo: **un APK único compilando en `main`** con el flujo Login → Lista → Perfil → *Solicitar servicio* → Estado, conectado a FastAPI.

## 1. Merge de ramas

```bash
git checkout main && git pull
git merge --no-ff origin/feat/android-catalogo     # Walter: base del proyecto, network/, ui/auth/, ui/prestadores/
git merge --no-ff origin/feat/android-servicios    # Ian: ui/servicios/, demo/
```

Las carpetas de código no se tocan entre carriles (**cero conflictos** en `.java`). Solo pueden chocar los archivos de **andamiaje** del carril 3, marcados con el comentario `ANDAMIAJE` en su cabecera. Regla: **gana la versión de Walter** y se le agrega lo del carril 3:

| Archivo | Qué hacer |
|---|---|
| `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/`, `gradlew*` | `git checkout --ours <archivo>` (versión de Walter ya en `main`). |
| `app/build.gradle.kts` | Versión de Walter + verificar que tenga: `viewBinding = true`, `buildConfig = true`, `minSdk ≥ 26`, los `buildConfigField` `USE_MOCK` y `API_BASE_URL`, y las dependencias `material`, `lifecycle-viewmodel`, `lifecycle-livedata`, `recyclerview`, `swiperefreshlayout`, `retrofit`, `converter-gson`, `logging-interceptor`. |
| `AndroidManifest.xml` | Versión de Walter + copiar las `<activity>` marcadas **CARRIL 3** (`CrearServicioActivity`, `DetalleServicioActivity`, `MisServiciosActivity`). `DemoServiciosActivity` se agrega **sin** `intent-filter` LAUNCHER (o se omite). |
| `res/values/strings.xml`, `colors.xml`, `themes.xml`, `res/xml/network_security_config.xml` | `git checkout --ours` (Walter). Los recursos propios del carril 3 usan prefijo `servicios_` y no chocan. |

> Si el paquete base de Walter **no** es `cl.utem.vecidatocl`, mover `ui/servicios/` a su paquete con *Refactor → Move* en Android Studio (actualiza imports de `BuildConfig`, `R` y `databinding` automáticamente).

## 2. Los dos puntos de unión entre carriles

**a) Intent del botón «Solicitar servicio» (Perfil de Walter → Ian)** — en el `onClick` del Perfil:

```java
startActivity(CrearServicioActivity.crearIntent(this, prestador.id, prestador.nombre));
// equivalente a:
// new Intent(this, CrearServicioActivity.class)
//     .putExtra("EXTRA_PRESTADOR_ID", prestador.id)        // String UUID
//     .putExtra("EXTRA_PRESTADOR_NOMBRE", prestador.nombre) // String
```

**b) Sesión (Login de Walter → Ian)** — `ui/servicios/data/SesionServicios.java` lee el JWT de
`SharedPreferences "vecidato_sesion"`, clave `"access_token"`. Si el Login de Walter guarda el token en otro lugar,
cambiar **solo** `obtenerToken()` para delegar en su `SessionManager`.

## 3. Pasar a la API real

1. `app/build.gradle.kts` → `buildConfigField("boolean", "USE_MOCK", "false")`.
2. Maximiliano: `uvicorn app.main:app --host 0.0.0.0 --port 8000` (o el módulo que corresponda).
3. Verificar en el navegador del emulador: `http://10.0.2.2:8000/docs`.
4. *Build → Rebuild Project* → Run.

## 4. Checklist de aceptación (marcar en el PR de ensamble)

- [ ] `./gradlew assembleDebug` y `./gradlew testDebugUnitTest` en verde en `main`.
- [ ] Login como Cliente A → lista filtrada → Perfil de B → «Solicitar servicio» abre el formulario **con el nombre de B** (Intent OK).
- [ ] Enviar → pantalla de estado con badge **SOLICITADO** y fecha UTC del servidor.
- [ ] Postman *POST /aceptar (B)* → «Actualizar estado» muestra **ACEPTADO**.
- [ ] Solicitar a uno mismo muestra «No puedes solicitarte un servicio a ti mismo» (409 E03).
- [ ] Sin servidor encendido, la app muestra «No hay conexión con el servidor…» y no se cierra.

## 5. Supuestos del contrato (confirmar con Maximiliano contra la Tabla B4)

El módulo es tolerante a variaciones comunes, pero estos son los nombres que espera:

| Elemento | Supuesto | Tolerancia ya implementada |
|---|---|---|
| Body `POST /v1/servicios` | `{prestador_id, oficio_id, sector_id, descripcion}` + header `Idempotency-Key` | **No** envía `cliente_id` (sale del JWT) |
| Respuesta servicio | `id, estado, cliente_id, prestador_id, oficio_id, sector_id, descripcion, creado_en, actualizado_en` | Acepta `created_at`/`updated_at`, `prestador_nombre`, `oficio_nombre`, `sector_nombre` opcionales |
| Estados | `solicitado`, `aceptado`, `rechazado`, `cancelado` | Cualquier otro se muestra como texto sin romper |
| Catálogos | `[{id, nombre}]` | También `{items: [...]}`, `{data: [...]}`; ids numéricos o UUID |
| Errores | `{codigo, mensaje}` | También `{detail: ...}` de FastAPI, `{error: {...}}` y los 422 de Pydantic |
| `/cancelar` | `POST /v1/servicios/{id}/cancelar` | Tras cancelar vuelve a leer el servicio (no depende del cuerpo de respuesta) |
