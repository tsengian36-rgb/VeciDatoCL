# Kit Demo (Carril 3 · Ian Tseng)

| Archivo | Para qué |
|---|---|
| `VeciDatoCL_Demo.json` | Colección Postman v2.1 (también se importa en **Bruno**: *Import → Postman Collection*). 17 requests con tests automáticos. |
| `VeciDatoCL_Local.postman_environment.json` | Variables: `base_url`, `supabase_url`, `supabase_anon_key` y credenciales demo (en blanco: las entrega Maximiliano). |
| `GUION_DEMO.md` | Guion cronometrado de 10 minutos, roles, checklist y Plan B. |

## Estructura de la colección

| Carpeta | Requests | Valida |
|---|---|---|
| 0 · Preparación | Login A, B, C (Supabase Auth) · `GET /v1/oficios` · `GET /v1/sectores` | Guarda `token_*`, `id_*` (claim `sub`), `oficio_id`, `sector_id` |
| 1 · Flujo principal | `GET /v1/prestadores?oficio&sector` · `GET /v1/prestadores/{id_b}` · `POST /v1/servicios` · `GET /v1/servicios/{id}` | Sin teléfono en vistas públicas; estado `solicitado`; cliente = actor del token; fecha UTC |
| 2 · Prestador B acepta | E06 (C intenta aceptar → 403) · `POST /aceptar` (B) · `GET` (A ve `aceptado`) | Transición de la Tabla B2 |
| 3 · Bloqueos en vivo | **E02** · **E03** (409 `PARTES_IGUALES`) · **E06** (403 `PROHIBIDO`) · **E07** (401 sin token) · aceptar dos veces (409) | Seguridad y reglas de negocio |

## Uso

1. Postman → *Import* → los dos `.json`. Seleccionar el environment **VeciDatoCL · Local** y completar los valores vacíos.
2. Ejecutar en orden (o *Run collection*). Las variables se encadenan solas.
3. Para aceptar un servicio creado **desde la app Android**: copiar su id (pantalla de estado, o Logcat) en la variable de colección `servicio_id` y ejecutar solo *POST /aceptar (B)*.

Por línea de comandos (11–12 dic., contra la API real):

```bash
npx newman run demo/VeciDatoCL_Demo.json -e demo/VeciDatoCL_Local.postman_environment.json
```

> La colección se validó con newman contra un simulador local: 17/17 requests y 33/33 aserciones en verde.
> Contra la API real puede requerir ajustar nombres de campos si difieren de la Tabla B4 (ver `docs/ENSAMBLE.md`, sección «Supuestos del contrato»).
