# TrazaMar — AquaSample (ALDEMAR SpA)

TrazaMar es una aplicación móvil Android con su propio backend, desarrollada para registrar, contar y dar trazabilidad a las muestras de choritos de ALDEMAR SpA, organizadas por centro, tren, línea de cultivo y fecha.

Proyecto de la asignatura DSY1105, sección 04V, realizado por el equipo NotFound-Devs. Todos los datos utilizados son ficticios.

## Contenido
1. [Integrantes](#integrantes)
2. [Problemática](#problemática)
3. [Funcionalidades](#funcionalidades)
4. [Arquitectura](#arquitectura)
5. [Estructura del repositorio](#estructura-del-repositorio)
6. [Cómo ejecutar el proyecto](#cómo-ejecutar-el-proyecto)
7. [Backend en detalle](#backend-en-detalle)
8. [Pruebas](#pruebas)
9. [Documentación](#documentación)
10. [Alcance y trabajo futuro](#alcance-y-trabajo-futuro)
11. [Tecnologías](#tecnologías)

## Integrantes
| Integrante | Rol en el proyecto |
|---|---|
| Matías Sandoval (Matias-SR) | Líder · Desarrollo FullStack (app Android) |
| Yonathan Machado (Yona36) | Backend y documentación |
| Maximiliano Cáceres (maxipiri-py) | Base de datos · backend Spring Boot · integración Retrofit |

## Problemática
Hoy el operador cuenta los choritos a mano y anota los datos en planillas, fotos y notas que quedan separadas. Esto provoca diferencias en los conteos, registros incompletos y reportes que toman mucho tiempo en armarse.

Con TrazaMar buscamos centralizar todo ese proceso: el operador registra la muestra con su fotografía, el supervisor la revisa según su rol, y el historial queda ordenado por línea de cultivo. Además, la app sigue funcionando sin conexión, que es lo que ocurre normalmente en terreno.

## Funcionalidades
- Inicio de sesión por rol. Si no hay conexión, la app permite ingresar con los usuarios guardados en el teléfono.
- Registro de muestras en cuatro pasos: datos de trazabilidad, fotografía de evidencia, conteo y mediciones, y resumen con envío.
- Cálculo de la densidad como individuos por metro de cuerda.
- Flujo de revisión: el operador envía la muestra, el supervisor la valida u observa, y el operador la corrige y la reenvía.
- Historial con filtros y pantalla de resumen con indicadores generales.
- Administración de usuarios y de catálogos (centros, trenes y líneas).
- Modo offline con sincronización posterior al backend.
- Condiciones marinas referenciales en la pantalla de Inicio, obtenidas desde una API externa.

### Roles
| Rol | Acceso en la app |
|---|---|
| Operador | Registra muestras y consulta su propio historial y resumen. Puede editar muestras en borrador u observadas, y eliminar solo borradores. |
| Supervisor | Revisa el historial completo (sin borradores) y valida u observa muestras pendientes o corregidas. |
| Analista | Consulta únicamente las muestras validadas, junto con el resumen general. |
| Admin | Administra usuarios y catálogos, y tiene acceso al historial y al resumen. También puede revisar muestras. |

### Estados de una muestra
`borrador → pendiente → observada → corregida → validada`

Al enviar una muestra desde borrador pasa a pendiente; si estaba observada, pasa a corregida. El supervisor la deja finalmente como validada u observada.

## Arquitectura
```
App Android (Kotlin + Jetpack Compose + Material 3, MVVM)
   │  Room (SQLite local, offline first) · DataStore (sesión)
   │  Retrofit + Gson ──────────────► API externa Open-Meteo Marine
   ▼                                 (temperatura del mar y altura de ola)
Backend Spring Boot 3 (REST + Swagger/OpenAPI)
   │  Spring Data JPA + Hibernate (dialecto SQLite)
   ▼
SQLite (trazamar.db)
```
- **Offline first:** la app guarda primero cada muestra en Room y luego intenta subirla al backend con Retrofit. Si no hay red, queda pendiente de sincronización y se sube más tarde desde la pantalla de Resumen. Como cada muestra tiene un `codigo` único (UUID), el backend no la duplica si llega más de una vez.
- **Seguridad:** el login entrega un token que se envía en el encabezado `Authorization: Bearer <token>`. Las contraseñas se almacenan con hash SHA-256 y cada endpoint protegido valida el rol del usuario.
- **Reglas de negocio:** el backend aplica las mismas reglas que la app (estado al enviar, comentario mínimo del supervisor, edición solo en borrador u observada) y verifica que el centro, el tren y la línea de una muestra se correspondan entre sí.
- **API externa:** el Inicio muestra la temperatura del mar y la altura de ola estimadas para el Seno de Reloncaví, consumiendo [Open-Meteo Marine](https://open-meteo.com/en/docs/marine-weather-api) mediante un segundo cliente Retrofit (`data/remote/MeteoApi.kt`). Es un dato referencial de modelo y no una medición del centro de cultivo. Si no hay internet, se muestra un aviso y el resto de la app sigue funcionando.

## Estructura del repositorio
```
app/                 App Android (cl.aldemar.trazamar)
  data/local/        Room: base de datos, DAOs y entidades
  data/remote/       Retrofit: ApiService (backend) y MeteoApi (Open-Meteo)
  data/repository/   Repositorios de autenticación, muestras, catálogos, usuarios y clima
  data/session/      Sesión (token y rol) con DataStore
  ui/                Pantallas, ViewModels, navegación y tema
  util/              Reglas de negocio y validaciones
trazamar-backend/    Backend Spring Boot + SQLite (Maven)
  controller/        Endpoints REST (autenticación, catálogos, muestras, usuarios)
  service/           Reglas de negocio
  repository/        Acceso a datos (Spring Data JPA)
  model/             Entidades: Usuario, Centro, Tren, Linea, Muestra
  dto/               Objetos de entrada y salida de la API
  security/          Hash SHA-256 y validación de token y rol
  exception/         Excepciones y manejo central de errores
  config/            Datos iniciales y configuración de OpenAPI
docs/                Documentación y evidencias del proyecto
```

## Cómo ejecutar el proyecto
El proyecto tiene dos partes que se ejecutan por separado: el backend y la app Android. Se recomienda levantar primero el backend. La app también funciona sin él, pero en modo offline y sin sincronizar.

### Requisitos
| Parte | Requisitos |
|---|---|
| Backend | Java 17 o superior y Maven (o un IDE que lo incluya, como IntelliJ IDEA) |
| App Android | Android Studio con JDK 17 · Gradle 8.7 · Android Gradle Plugin 8.5.2 · Kotlin 1.9.24 · `compileSdk` 34 · `minSdk` 26 |
| Prueba en equipo real | Teléfono Android 8.0 (API 26) o superior en la misma red WiFi que el computador |

### 1. Backend
1. Abrir la carpeta `trazamar-backend/` en IntelliJ o VS Code y esperar a que Maven descargue las dependencias.
2. Ejecutar la clase `TrazamarBackendApplication`. Desde la terminal, el equivalente es:
   ```
   cd trazamar-backend
   mvn spring-boot:run
   ```
3. Verificar que el servidor está activo abriendo Swagger UI en http://localhost:8080/swagger-ui.html

Algunos puntos a tener en cuenta:
- El servidor usa el puerto `8080`, configurable en `trazamar-backend/src/main/resources/application.properties`.
- La base `trazamar.db` (SQLite) se crea automáticamente en la carpeta desde donde se ejecuta el backend, y las tablas se generan solas. Conviene ejecutarlo siempre desde `trazamar-backend/` para no crear archivos `.db` duplicados en otros lugares.
- Si las tablas están vacías, se cargan datos de ejemplo (ver [Datos iniciales](#datos-iniciales)). Para reiniciar todo basta con detener el servidor, borrar `trazamar.db` y volver a ejecutarlo.

### 2. App Android
1. Abrir la raíz del repositorio (la carpeta que contiene `app/` y `trazamar-backend/`) en Android Studio.
2. Esperar a que termine la sincronización de Gradle.
3. Crear o elegir un emulador (o conectar un teléfono) y ejecutar la app con el botón ▶.
4. Iniciar sesión con alguno de los usuarios de prueba (contraseña `1234`): `OP-01`, `OP-02`, `SUP-01`, `AN-01` o `ADMIN-01`.

La app solicita permiso de cámara para la evidencia fotográfica.

**Conexión con el backend**
- En el **emulador**, la app se conecta a `http://10.0.2.2:8080/api/`, que es la dirección con la que el emulador accede al `localhost` del computador. No requiere ningún cambio.
- En un **teléfono físico**, se debe cambiar `BASE_URL` en `app/src/main/java/cl/aldemar/trazamar/data/remote/RetrofitInstance.kt` por la IP del computador en la red local, por ejemplo `http://192.168.1.15:8080/api/`. El teléfono y el computador deben estar en la misma red, y el firewall del computador debe permitir conexiones al puerto 8080.

**Si el login no conecta con el backend:** primero se comprueba que el backend esté en ejecución y que `BASE_URL` sea la correcta. Cuando no hay conexión, la app deja ingresar con los usuarios guardados en el teléfono, pero si el backend responde que la clave es incorrecta, no usa el modo offline y muestra el error.

**Nota sobre Gradle:** el repositorio incluye solo `gradle-wrapper.properties`, sin `gradlew` ni `gradle-wrapper.jar`. Por eso los comandos `./gradlew` de la sección de pruebas se ejecutan desde Android Studio, o bien después de generar el wrapper con `gradle wrapper --gradle-version 8.7`.

### 3. Instalar la APK
1. Descargar la APK release firmada (`app-release.apk`) entregada en AVA. La llave de firma (`.jks`) no se incluye en el repositorio.
2. En el teléfono, permitir la instalación de apps desconocidas e instalarla.

La APK usa la misma `BASE_URL` con la que fue compilada, por lo que para sincronizar con un backend debe apuntar a una dirección accesible desde el teléfono. Sin backend, la app funciona en modo offline.

## Backend en detalle

### Datos iniciales
Al iniciar, si las tablas están vacías, el backend carga estos datos de ejemplo:
- Cinco usuarios (contraseña `1234`): `OP-01` y `OP-02` (operador), `SUP-01` (supervisor), `AN-01` (analista) y `ADMIN-01` (admin).
- Catálogo: Centro El Melón (Tren 1 con Línea 1 y Línea 2) y Centro Ancud Norte (Tren A con Línea A1).
- Tres muestras en estados pendiente, validada y borrador.

### Autenticación y roles
El login se realiza en `POST /api/auth/login` con `username` y `password`, y devuelve un token junto con los datos del usuario, incluido su rol. Los endpoints protegidos requieren el encabezado `Authorization: Bearer <token>`. Para probarlos en Swagger, se inicia sesión, se copia el token recibido y se pega en el botón **Authorize**.

| Código | Cuándo ocurre |
|---|---|
| 401 | Falta el token, es inválido o la cuenta está desactivada |
| 403 | El rol del usuario no tiene permiso para la acción |
| 404 | El recurso solicitado no existe |

### Endpoints

#### Autenticación
| Método | URL | Rol | Qué hace |
|---|---|---|---|
| POST | /api/auth/login | — | Iniciar sesión (devuelve token y rol) |
| GET | /api/auth/me | token | Ver el usuario del token |

#### Catálogos
| Método | URL | Rol | Qué hace |
|---|---|---|---|
| GET | /api/catalogos/centros | — | Listar centros activos |
| GET | /api/catalogos/trenes?centroId= | — | Listar trenes (opcional: de un centro) |
| GET | /api/catalogos/lineas?trenId= | — | Listar líneas (opcional: de un tren) |
| POST | /api/catalogos/centros | admin | Crear centro |
| POST | /api/catalogos/trenes | admin | Crear tren |
| POST | /api/catalogos/lineas | admin | Crear línea |

#### Muestras
| Método | URL | Rol | Qué hace |
|---|---|---|---|
| GET | /api/muestras?estado=&centroId=&lineaId= | — | Listar (filtros opcionales) |
| GET | /api/muestras/{id} | — | Obtener una |
| POST | /api/muestras | — | Crear (queda en borrador) |
| PUT | /api/muestras/{id} | — | Editar (solo borrador u observada) |
| DELETE | /api/muestras/{id} | operador, admin | Eliminar (solo borrador) |
| POST | /api/muestras/{id}/enviar | operador, admin | Enviar a revisión |
| PATCH | /api/muestras/{id}/revision | supervisor, admin | Validar u observar |

#### Usuarios
| Método | URL | Rol | Qué hace |
|---|---|---|---|
| GET | /api/usuarios | admin | Listar usuarios |
| POST | /api/usuarios | admin | Crear usuario con su rol |
| PATCH | /api/usuarios/{id}/activo?activo= | admin | Activar o desactivar |

### Reglas de negocio
- Al crear una muestra, el centro, el tren y la línea deben existir y pertenecer uno al otro. La muestra siempre queda en borrador.
- Cada muestra incluye un `codigo` único (UUID) generado por la app. Si llega uno que ya existe, por ejemplo al sincronizar después de estar offline, el backend devuelve la muestra existente en lugar de crear otra.
- Solo se pueden editar muestras en borrador u observadas, y solo se pueden eliminar las que están en borrador.
- Para enviar a revisión, la muestra debe estar en borrador u observada y tener un conteo mayor a 0. Una muestra observada pasa a corregida; en los demás casos pasa a pendiente.
- Solo se revisan muestras pendientes o corregidas. El resultado debe ser `validada` u `observada`, y para observar se exige un comentario de al menos 5 caracteres.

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

La cobertura se mide sobre la capa de lógica (reglas de negocio, validaciones, utilidades de autenticación e integración con la API externa) y alcanza un 100 % de líneas y un 97,7 % de ramas. Las pantallas Compose, Room y la navegación no entran en este porcentaje porque se validan con las pruebas funcionales descritas más abajo.

![Cobertura Kover](docs/evidencias/cobertura-kover.png)

### Pruebas funcionales de pantallas (Compose UI Test) · `app/src/androidTest`
11 pruebas, 0 fallas, ejecutadas en emulador desde Android Studio.
| Archivo | Qué valida |
|---|---|
| `LoginScreenTest` | Campos visibles, error con campos vacíos y login de operador |
| `HomeScreenTest` | Cada rol ve solo sus accesos y "Nueva muestra" navega correctamente |
| `NuevaMuestraScreenTest` | Paso 1 del formulario y bloqueo cuando faltan datos |
| `FlujoLoginInicioTest` | Flujo completo: login de supervisor hasta el Inicio |

## Documentación
La carpeta `docs/` contiene la evidencia de la Clase 01 (MVP y caso de prueba) y las capturas de evidencia, como la cobertura de Kover.

## Alcance y trabajo futuro
Se implementó el login por rol, el registro de muestras con foto y conteo, el flujo de revisión, el historial con filtros, el resumen, la administración de usuarios y catálogos, el modo offline con sincronización, el backend propio con Swagger y la integración con una API externa.

Quedan pendientes para una próxima versión la sincronización automática en segundo plano (WorkManager) y la exportación de reportes a PDF.

## Tecnologías
Kotlin · Jetpack Compose · Material 3 · MVVM · Room · DataStore · Retrofit · Gson · Coil · Open-Meteo · JUnit · MockK · Compose UI Test · Kover · Java 17 · Spring Boot 3.3 · Spring Data JPA · SQLite · springdoc-openapi (Swagger)
