# AUTHENTICATE — Prototipo 3 (AUTHENTICUS 3)

Solución de fichaje laboral del Ayuntamiento de Donostia/San Sebastián, desarrollada para la asignatura **Diseño de Software** (Universidad de Deusto).

Un trabajador pasa su tarjeta por una puerta. El servicio de autentificación comprueba su cara con el servicio de verificación facial y, si es correcta, registra el fichaje en el servicio central. El servicio central valida al usuario y guarda los datos en el servicio de almacenamiento. La aplicación de escritorio (back-office) gestiona los usuarios y genera los informes llamando al central. Desde el prototipo 3, una interfaz web (`user_interface`) permite usar esa aplicación desde el navegador.

## Servicios

El sistema son seis piezas independientes, cada una en su carpeta y con su propio Gradle Wrapper:

| Carpeta | Puerto | Tecnología | Función |
|---|---|---|---|
| `user_interface/` | 8084 | Spring Boot (interfaz web proporcionada) | Interfaz de usuario: gestión de trabajadores e informe de asistencia en el navegador. Habla con la aplicación de escritorio por REST. |
| `servicio-app-escritorio/` | 8083 | Spring Boot | Back-office: lógica de alta, baja, modificación, consulta y eliminado de usuarios, e informes. Habla con el central por REST. |
| `servicio-central/` | 8080 | Spring Boot | Valida y registra los fichajes y da acceso a los datos de usuarios y fichajes. Habla con el almacenamiento por REST. |
| `servicio-almacenamiento/` | 8082 | Spring Boot + JPA + H2 | Persistencia de usuarios y fichajes. |
| `servicio-autentificacion/` | 8081 | Spring Boot | Dispositivo de la puerta: recibe la tarjeta y registra el fichaje en el central. |
| `servicio-verificacion-facial/` | 9090 | Java plano (sockets TCP) | Compara dos vectores biométricos y devuelve si coinciden. |

```text
Puerta (Postman) → servicio-autentificacion (8081) ──REST──→ servicio-central (8080) ──REST──→ servicio-almacenamiento (8082) → H2
                          │                                        ↑
                          └──sockets TCP──→ verificacion (9090)    └──REST── servicio-app-escritorio (8083) ←REST── user_interface (8084) ← navegador
                                                                                                              ↖ Postman / Swagger
```

Cada servicio tiene su propio README con más detalle (autentificación y verificación facial).

## Requisitos

- Java 21
- No hace falta instalar Gradle: cada carpeta incluye su Gradle Wrapper.

## Cómo arrancarlo

El **orden importa**: el central necesita el almacenamiento en marcha, y la autentificación necesita el central y la verificación facial.

Abre una terminal por servicio. En Windows se usa `.\gradlew.bat`; en Linux o macOS, `./gradlew`.

```powershell
# 1. Almacenamiento (puerto 8082)
cd servicio-almacenamiento
.\gradlew.bat bootRun

# 2. Central (puerto 8080)
cd servicio-central
.\gradlew.bat bootRun

# 3. Verificación facial (puerto 9090), solo si se prueba la autentificación
cd servicio-verificacion-facial
.\gradlew.bat run

# 4. Autentificación (puerto 8081), solo si se prueba la puerta
cd servicio-autentificacion
.\gradlew.bat bootRun

# 5. Aplicación de escritorio (puerto 8083), para gestionar usuarios y sacar informes
cd servicio-app-escritorio
.\gradlew.bat bootRun

# 6. Interfaz de usuario (puerto 8084), para usar la aplicación de escritorio desde el navegador
cd user_interface
.\gradlew.bat bootRun
```

Para gestionar usuarios y generar informes bastan los pasos 1, 2 y 5 (y el 6 si se usa la interfaz web, en http://localhost:8084). Para fichar por la puerta hacen falta el 1, 2, 3 y 4.

Cada servicio con API REST tiene Swagger UI:

- Interfaz de usuario: http://localhost:8084 (página web, sin Swagger)
- Aplicación de escritorio: http://localhost:8083/swagger-ui/index.html
- Central: http://localhost:8080/swagger-ui/index.html
- Almacenamiento: http://localhost:8082/swagger-ui/index.html
- Autentificación: http://localhost:8081/swagger-ui/index.html

### Datos de prueba y base de datos

El almacenamiento guarda los datos en un fichero H2 (`./data/almacenamiento_db`), por lo que **se conservan al reiniciar**. La primera vez que arranca, con la base de datos vacía, carga 8 usuarios y sus fichajes (`config/DatosPrueba`).

Los vectores biométricos de los datos de prueba son numéricos de cinco componentes (por ejemplo, TRA001: `0.15, -0.42, 0.88, 0.31, -0.09`, igual que `captura_rostro.json`).

Para volver a los datos iniciales, detén el almacenamiento y borra la carpeta `data/`. **No arranques dos copias del almacenamiento a la vez**: la base H2 en fichero se bloquea («file is locked») y la segunda no carga los datos. Esa carpeta se crea en el directorio desde el que se arranca el servicio y está excluida de git.

La consola H2 está habilitada en http://localhost:8082/h2-console (JDBC URL: `jdbc:h2:file:./data/almacenamiento_db`, usuario `sa`, sin contraseña).

## Aplicación de escritorio (back-office)

Contiene la **lógica de la gestión de usuarios y de los informes**. Es un servicio REST que se prueba con Postman o Swagger y que usa la interfaz de usuario (apartado siguiente). No guarda datos: todo lo pide y lo guarda en el servicio central por REST.

```text
Controlador (facade) → Servicio (service) → AccesoCentral (access) → REST → servicio-central
```

La dirección del central se configura en `servicio-app-escritorio/src/main/resources/application.properties`:

```properties
central.url=http://localhost:8080
```

### Usuarios

| Método | Ruta | Operación | Respuestas |
|---|---|---|---|
| `POST` | `/usuarios` | Alta de un usuario. | `201`; `409` si el identificador ya existe |
| `PUT` | `/usuarios/{idTrabajador}/baja` | Baja: cambia el estado y registra la fecha de baja, conserva sus datos y fichajes. | `204`; `404` |
| `PUT` | `/usuarios/{idTrabajador}` | Modificación de los datos personales. | `204`; `404` |
| `GET` | `/usuarios/{idTrabajador}` | Consulta de un usuario. | `200`; `404` |
| `GET` | `/usuarios` | Consulta de todos los usuarios, también los de baja. | `200` |
| `DELETE` | `/usuarios/{idTrabajador}` | Eliminado: borra el usuario **y todos sus fichajes**. | `204`; `404` |

Ejemplo de alta (la fecha de alta y el estado los asigna la aplicación):

```json
{
  "nombre": "Ane",
  "apellidos": "Etxeberria Lasa",
  "dni": "11111111A",
  "idTrabajador": "TRA001",
  "vectorBiometrico": "0.15, -0.42, 0.88, 0.31, -0.09"
}
```

El alta y la modificación validan el vector biométrico (lista no vacía de números separados por comas) y responden `400` si no es válido.

Diferencia entre **baja** y **eliminado**: la baja deja al usuario en el sistema con estado `false` y conserva sus fichajes; el eliminado borra sus datos y todos sus fichajes.

### Informes

```http
GET /informes?inicio=2026-10-05&fin=2026-10-09
```

Las fechas, en formato `AAAA-MM-DD`, son obligatorias e incluyen ambos extremos. Un único informe devuelve:

- `altas`: trabajadores dados de alta en el periodo.
- `bajas`: trabajadores dados de baja en el periodo (los eliminados no aparecen).
- `fichajesCorrectosPorTrabajador`: días correctos de cada trabajador activo. Un día es **correcto** si tiene exactamente dos fichajes y entre ambos pasan al menos ocho horas.
- `fechaInicio` y `fechaFin`: el periodo del informe.
- `fichajesPorTrabajador`: historial de fichajes (con su `tipo`, `ENTRADA` o `SALIDA`) de los trabajadores con fichajes correctos, ordenado por fecha. Lo usa la interfaz para mostrar el registro de entradas y salidas.

Respuestas: `200`; `400` si alguna fecha tiene un formato incorrecto o si la de fin es anterior a la de inicio.

## Interfaz de usuario (prototipo 3)

Aplicación web proporcionada por el profesor (`user_interface/`, puerto 8084) con dos pestañas: **User management** (alta, edición, baja, eliminado de trabajadores) y **Attendance report** (informe entre dos fechas). No accede a nada más que a la aplicación de escritorio, cuya dirección se configura en `user_interface/src/main/resources/application.properties`:

```properties
server.port=8084
authenticate.api.base-url=http://localhost:8083
```

La interfaz usa un modelo y unas rutas distintas de las de nuestra API (inglés, `/api/users`, `/api/reports/attendance`). Para no tocar sus pantallas se ha aplicado el **patrón Adaptador** en su capa `external`: `AuthenticateApiClient` implementa `IAuthenticateApiClient` y traduce entre el modelo de la interfaz (`Employee`, `AttendanceReport`) y los DTO de nuestra API (`UsuarioApiDTO`, `InformeApiDTO`, `FichajeApiDTO`). Como nuestra API no devuelve cuerpo en el alta ni en la modificación, el cliente vuelve a consultar al trabajador tras escribir.

Los errores de la aplicación de escritorio llegan a la pantalla con un mensaje (`400` vector no válido, `404` no existe, `409` ya existe).

### Lo que no está implementado

- **Reactivar a un trabajador dado de baja (botón *Activate*).** Nuestra API no tiene esa operación y el alta (`POST /usuarios`) rechaza con `409` un identificador ya existente aunque esté de baja. El botón responde `501` con el mensaje «Reactivating an employee is not compatible with the desktop app REST API.» y el estado no cambia.
- La pantalla muestra como activos a los trabajadores con actividad en el periodo del informe (no el censo completo) y los contadores de entradas y salidas coinciden (días correctos), porque nuestro informe se basa en altas, bajas y días correctos.

## Servicio central

### Arquitectura

```text
Controlador (facade) → Servicio (service) → AccesoDatosCentral (access) → REST → servicio-almacenamiento
```

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controladores | `facade` | Recibir peticiones HTTP, llamar a los servicios y devolver el código de respuesta. |
| Servicios | `service` | Validar los fichajes y dar acceso a los datos de usuarios. |
| Acceso a datos | `access` | Llamar al servicio de almacenamiento por REST (`RestClient`). |
| Entidades | `entity` | `Usuario` y `Fichaje` (con el enum `TipoFichaje` dentro). |
| DTO | `dto` | Datos intercambiados con los clientes, documentados con `@Schema`. |

`AccesoDatosCentral` es un único `@Repository`, inyectado por constructor en los servicios. La dirección del almacenamiento se configura en `servicio-central/src/main/resources/application.properties`:

```properties
almacenamiento.url=http://localhost:8082
```

### Usuarios (acceso a datos, lo usa la aplicación de escritorio)

El central no aplica las reglas de alta, baja o modificación: solo guarda, consulta y elimina usuarios.

| Método | Ruta | Operación | Respuestas |
|---|---|---|---|
| `POST` | `/usuarios` | Guarda el usuario tal y como llega (lo crea o lo actualiza). | `200` |
| `GET` | `/usuarios/{idTrabajador}` | Consulta de un usuario. | `200`; `404` |
| `GET` | `/usuarios` | Consulta de todos los usuarios, también los de baja. | `200` |
| `DELETE` | `/usuarios/{idTrabajador}` | Borra el usuario **y todos sus fichajes**. | `204`; `404` |

### Fichajes

| Método | Ruta | Operación | Respuestas |
|---|---|---|---|
| `POST` | `/fichajes` | Registrar un evento de puerta. | `201`; `409` si se rechaza |
| `GET` | `/fichajes?inicio=AAAA-MM-DD&fin=AAAA-MM-DD` | Fichajes de todos los trabajadores entre dos fechas, cada uno con su `tipo` (lo usa la aplicación de escritorio para los informes). | `200`; `400` |

```json
{
  "idTrabajador": "TRA001",
  "idEdificio": "ED01",
  "idPuerta": "PU01",
  "timestamp": "2026-10-05T08:00:00"
}
```

El tipo lo asigna el servidor; el cliente no lo envía. Reglas:

- El usuario debe existir y estar de alta.
- El fichaje no puede ser anterior a la fecha de alta del usuario.
- El primer evento del día de un trabajador es `ENTRADA`; el segundo y los siguientes son `SALIDA`. Si hay más de dos eventos en un día, el último cuenta como salida.

## Servicio de almacenamiento

Base de datos del sistema. Solo lo usa el servicio central. Todas las rutas empiezan por `/almacenamiento`.

| Método | Ruta | Operación | Respuestas |
|---|---|---|---|
| `POST` | `/almacenamiento/usuarios` | Guarda un usuario (lo crea o actualiza). | `201` |
| `GET` | `/almacenamiento/usuarios` | Todos los usuarios. | `200` |
| `GET` | `/almacenamiento/usuarios/{idTrabajador}` | Un usuario. | `200`; `404` |
| `DELETE` | `/almacenamiento/usuarios/{idTrabajador}` | Borra el usuario y sus fichajes (en una transacción). | `204`; `404` |
| `POST` | `/almacenamiento/fichajes` | Guarda un fichaje. | `201` |
| `GET` | `/almacenamiento/fichajes/{idTrabajador}?dia=AAAA-MM-DD` | Fichajes de un trabajador; `dia` es opcional. | `200` |
| `GET` | `/almacenamiento/fichajes?inicio=AAAA-MM-DD&fin=AAAA-MM-DD` | Fichajes de todos entre dos fechas. | `200` |

Los datos viajan como DTOs (`UsuarioDTO`, `FichajeDTO`), no como entidades JPA.

## Datos de prueba

Se cargan 8 usuarios: seis de alta y dos de baja. Sirven para probar el informe del **05/10/2026 al 09/10/2026**.

| Usuario | Situación | Días correctos |
|---|---|---|
| TRA001 — Ane | Activa desde antes del periodo | 2 |
| TRA002 — Jon | Alta el 06/10 | 2 |
| TRA003 — Miren | Baja el 08/10 | no cuenta; aparece en bajas |
| TRA004 — Iker | Baja el 15/09 | no aparece |
| TRA005 — Leire | Un día con tres fichajes | 1 |
| TRA006 — Maialen | Sin fichajes | 0 |
| TRA007 — Unai | Alta el 09/10, sin fichajes | 0 |
| TRA008 — Nerea | Un día de exactamente ocho horas | 1 |

Para ese intervalo, el informe debe dar: altas `TRA002` y `TRA007`; bajas `TRA003`; y `TRA001: 2`, `TRA002: 2`, `TRA005: 1`, `TRA006: 0`, `TRA007: 0`, `TRA008: 1`.

## Pruebas

Tests del servicio central, la aplicación de escritorio y la interfaz de usuario. Los dos primeros usan una versión en memoria del acceso a datos y la interfaz un cliente simulado, así que no necesitan los otros servicios:

```powershell
cd servicio-central
.\gradlew.bat test

cd ..\servicio-app-escritorio
.\gradlew.bat test

cd ..\user_interface
.\gradlew.bat test
```

Prueba manual recomendada, con almacenamiento, central y aplicación de escritorio arrancados (los pasos 1 a 5 se hacen en el puerto 8083; para fichar se usa el 8081 o el 8080):

1. Generar el informe del 05/10 al 09/10 y comparar con la tabla anterior.
2. Dar de alta un usuario, fichar con él y consultarlo.
3. Darlo de baja y comprobar que sigue en `GET /usuarios` y que ya no puede fichar.
4. Eliminarlo (`DELETE`) y comprobar que `GET /usuarios/{id}` da `404` y que sus fichajes han desaparecido.
5. Registrar tres fichajes de un trabajador el mismo día: los tres dan `201` y ese día no cuenta como correcto en el informe.
6. Abrir http://localhost:8084 y repetir desde la interfaz: listar, crear (también con un vector no válido), editar, desactivar, intentar activar (`501`), eliminar y generar el informe del 05/10 al 09/10 (y con las fechas al revés).

## Tecnologías

Java 21 · Spring Boot 4.1.2 · Gradle Wrapper · springdoc-openapi 2.3.0 · H2.

## Equipo

Equipo 10 — Diseño de Software, Universidad de Deusto, campus de Donostia.
