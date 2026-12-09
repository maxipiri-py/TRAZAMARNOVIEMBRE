# TrazaMar — AquaSample (ALDEMAR SpA)

App móvil y backend para el **registro, conteo y trazabilidad de muestras de choritos** por centro, tren, línea y fecha.
DSY1105 · Sección 04V · Equipo **NotFound-Devs**. Todos los datos son ficticios.

## Integrantes
| Integrante | Rol en el proyecto |
|---|---|
| Matías Sandoval (Matias-SR) | Líder · Desarrollo FullStack (app Android) |
| Yonathan Machado (Yona36) | Backend y documentación |
| Maximiliano Cáceres (maxipiri-py) | Base de datos · backend Spring Boot · integración Retrofit |

## Problemática
El operador cuenta choritos a mano y registra los datos en planillas, fotos y notas por separado. Eso genera diferencias de conteo, registros incompletos y reportes lentos de armar.
TrazaMar centraliza el registro con fotografía, el flujo de revisión por rol y el historial por línea de cultivo, y funciona sin conexión en terreno.

## Planificación
El trabajo se organiza en un tablero Trello (Por hacer / En progreso / Hecho) con responsables y fechas por tarea.

![Tablero Trello](docs/evidencias/trello-planificacion.jpg)

## Arquitectura
```
App Android (Kotlin + Jetpack Compose + Material 3, MVVM)
   │  Room (SQLite local, offline first)
   │  Retrofit + Gson ──────────────► API externa Open-Meteo Marine
   ▼                                 (temperatura del mar y altura de ola)
Backend Spring Boot 3 (REST + Swagger/OpenAPI)
   │  Spring Data JPA
   ▼
SQLite (trazamar.db)
```
- **Offline first:** la app guarda primero en Room y luego sincroniza con el backend. Sin red, la muestra queda pendiente y se sube después, sin duplicarse gracias a su `codigo` único.
- **Roles:** operador (registra y envía), supervisor (valida u observa), analista (consulta) y admin (usuarios y catálogos).
- **API externa:** la pantalla de Inicio muestra la temperatura del mar y la altura de ola estimadas del Seno de Reloncaví, consumiendo [Open-Meteo Marine](https://open-meteo.com/en/docs/marine-weather-api) con un segundo cliente Retrofit (`data/remote/MeteoApi.kt`). Es un dato referencial; si no hay internet se muestra un mensaje y la app sigue funcionando.
- **Estados de una muestra:** borrador → pendiente → observada → corregida → validada.

## Estructura del repositorio
```
app/                 App Android (cl.aldemar.trazamar)
trazamar-backend/    Backend Spring Boot + SQLite
docs/                Documentación del proyecto
```

## Backend: cómo ejecutarlo
Requisitos: Java 17 o superior.
1. Abrir `trazamar-backend/` en VS Code o IntelliJ.
2. Ejecutar `TrazamarBackendApplication` (o `mvn spring-boot:run`).
3. **Swagger UI:** http://localhost:8080/swagger-ui.html

La base `trazamar.db` se crea automáticamente con datos de ejemplo.
Usuarios demo (contraseña `1234`): `OP-01`, `OP-02`, `SUP-01`, `AN-01`, `ADMIN-01`.

### Endpoints
| Método | Endpoint | Rol requerido |
|---|---|---|
| POST | /api/auth/login | — |
| GET | /api/auth/me | token |
| GET | /api/catalogos/centros · /trenes · /lineas | — |
| POST | /api/catalogos/centros · /trenes · /lineas | admin |
| GET | /api/muestras (filtros: estado, centroId, lineaId) | — |
| GET | /api/muestras/{id} | — |
| POST | /api/muestras | — |
| PUT | /api/muestras/{id} | — (solo en borrador u observada) |
| DELETE | /api/muestras/{id} | operador, admin |
| POST | /api/muestras/{id}/enviar | operador, admin |
| PATCH | /api/muestras/{id}/revision | supervisor, admin |
| GET / POST | /api/usuarios | admin |
| PATCH | /api/usuarios/{id}/activo | admin |

El token se envía como `Authorization: Bearer <token>` (botón **Authorize** en Swagger).

## App Android: cómo ejecutarla
1. Levantar primero el backend.
2. Abrir la raíz del repositorio en Android Studio y ejecutar ▶.
3. En el emulador, la app se conecta a `http://10.0.2.2:8080/api/`. Para un teléfono físico, cambiar `BASE_URL` en `app/src/main/java/cl/aldemar/trazamar/data/remote/RetrofitInstance.kt` por la IP del PC.

### Instalar la APK
1. Descargar la APK release firmada (`app-release.apk`) entregada en AVA. La llave de firma (`.jks`) no se sube al repositorio.
2. En el teléfono, permitir "instalar apps desconocidas" e instalarla.

## Pruebas
### Pruebas unitarias (JUnit 4 + MockK) · `app/src/test`
46 pruebas, 0 fallas. Se ejecutan con `./gradlew testDebugUnitTest`.
| Archivo | Qué valida |
|---|---|
| `ReglasTest`, `ReglasCompletasTest` | Densidad, estados al enviar y permisos por rol (editar, eliminar, revisar, ver) |
| `ValidadorTest` | Validaciones del formulario de muestra y del comentario del supervisor |
| `ClimaMarinoRepositoryTest` | API externa Open-Meteo simulada con MockK (éxito, sin internet, sin datos) |
| `ClimaMarinoViewModelTest` | Estado del ViewModel del clima con el repositorio simulado |
| `ApiServiceMockTest` | Contrato del login del backend simulado con MockK (200 y 401) |
| `AuthUtilTest` | Hash SHA-256 igual al del backend y conversión de usuarios |

### Cobertura (Kover)
`./gradlew koverHtmlReportDebug` → `app/build/reports/kover/htmlDebug/index.html`

Se mide sobre la **capa de lógica** (reglas de negocio, validaciones, utilidades de autenticación e integración con la API externa): **100 % de líneas y 97,7 % de ramas**. Las pantallas Compose, Room y la navegación no se incluyen en este porcentaje porque se validan con las pruebas funcionales de abajo.

![Cobertura Kover](docs/evidencias/cobertura-kover.png)

### Pruebas funcionales de pantallas (Compose UI Test) · `app/src/androidTest`
11 pruebas, 0 fallas, ejecutadas en emulador (Android Studio → ▶ junto a cada clase).
| Archivo | Qué valida |
|---|---|
| `LoginScreenTest` | Campos visibles, error con campos vacíos, login de operador |
| `HomeScreenTest` | Cada rol ve solo sus accesos; "Nueva muestra" navega |
| `NuevaMuestraScreenTest` | Paso 1 del formulario y bloqueo sin datos |
| `FlujoLoginInicioTest` | Flujo real: login de supervisor hasta el Inicio |

## Alcance y trabajo futuro
Implementado: login por rol, registro de muestras con foto y conteo, flujo de revisión, historial con filtros, resumen, administración de usuarios y catálogos, modo offline con sincronización, backend propio con Swagger y API externa.
Pendiente para una próxima versión: sincronización automática en segundo plano (WorkManager) y exportación de reportes a PDF.

## Tecnologías
Kotlin · Jetpack Compose · Material 3 · MVVM · Room · DataStore · Retrofit · Gson · Coil · Open-Meteo · JUnit · MockK · Compose UI Test · Kover · Spring Boot · Spring Data JPA · SQLite · springdoc-openapi (Swagger)
