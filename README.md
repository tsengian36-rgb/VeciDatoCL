# VeciDatoCL — Demo funcional (TT1 · UTEM)

Plataforma que conecta vecinos de Puente Alto con prestadores de oficios (gasfitería, electricidad, etc.).
Demo en vivo: **Android (Java) → API REST FastAPI → Supabase (PostgreSQL 16 + Auth)**.

Equipo: Maximiliano Rubio · Walter Olarte · Ian Tseng

## Carpetas y responsables (contrato congelado)

| Carpeta | Responsable | Rama |
|---|---|---|
| `backend/` | Maximiliano Rubio | `feat/backend-api` |
| `android/.../network/`, `ui/auth/`, `ui/prestadores/`, `tests/` | Walter Olarte | `feat/android-catalogo` |
| `android/.../ui/servicios/`, `demo/` | Ian Tseng | `feat/android-servicios` |

## Cronograma

- 3–9 dic: cada carril trabaja por separado (Android con `BuildConfig.USE_MOCK = true`).
- 10 dic: merge de las ramas Android en `main`, `USE_MOCK = false` → `http://10.0.2.2:8000`.
- 11–12 dic: pruebas contra la API real · 13 dic: ensayo general · 14 dic: presentación.

## Carril 3 (Ian) — estado

- `android/app/src/main/java/cl/utem/vecidatocl/ui/servicios/` — C1 Crear solicitud, C2 Estado del servicio (+ Mis servicios). Ver su `README.md`.
- `demo/` — C3 colección Postman, environment y guion de 10 minutos.
- `docs/ENSAMBLE.md` — C4 pasos del merge del 10 dic. y supuestos del contrato.

Abrir `android/` en Android Studio (Ladybug o superior, JDK 17). Con `USE_MOCK = true` la app arranca en el laboratorio del carril 3 y funciona sin servidor.
