# CoWorkHub

Aplicación web para la gestión de una red de coworking. Permite administrar **sedes, salas, equipamiento, servicios adicionales, planes de membresía, miembros y reservas**. Evita reservas duplicadas (también con solicitudes simultáneas), controla las horas que consume cada miembro, aplica una regla uniforme para el cobro de cancelaciones y garantiza que cada usuario acceda solo a lo que le corresponde según su rol.

- **Backend:** API REST con Spring Boot (JWT stateless).
- **Frontend:** HTML, CSS y JavaScript que consume la API (servido por la misma aplicación).
- **Base de datos:** MySQL 8.

> Proyecto final Spring Boot R2 · Campuslands · trabajo individual.
>
> **Análisis y diseño** (alcance, actores, casos de uso, glosario, modelo entidad-relación, trazabilidad y supuestos): [docs/ANALISIS_Y_DISENO.md](docs/ANALISIS_Y_DISENO.md)

## Integrante

| Nombre | Rol |
|---|---|
| Julian Agudelo | Desarrollo backend y frontend |

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje |
| Spring Boot | 4.1.1 | Web MVC, Data JPA, Validation, Actuator, Security |
| Spring Security + OAuth2 Resource Server | 7.x | JWT HS256 stateless, `@PreAuthorize` |
| Hibernate | 7.x | ORM (JPA) |
| MySQL | 8.4 | Base de datos |
| springdoc-openapi | 3.2.0 | Swagger UI y OpenAPI 3 |
| Maven | 3.9+ | Construcción |
| JUnit 5, Mockito, AssertJ, H2 | — | Pruebas |
| HTML, CSS, JavaScript (fetch) | — | Frontend |

## Requisitos previos

- **JDK 21** (`java -version`).
- **Maven 3.9 o superior** (`mvn -v`).
- **MySQL 8** instalado, **o** **Docker** para levantarlo en un contenedor.
- Opcional: Postman o Insomnia para la colección de pruebas.

## 1. Crear la base de datos

La conexión está en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coworkhub
spring.datasource.username=coworkhub
spring.datasource.password=coworkhub
```

### Opción A · MySQL instalado

Entre a MySQL como `root` y ejecute:

```sql
CREATE DATABASE coworkhub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'coworkhub'@'localhost' IDENTIFIED BY 'coworkhub';
GRANT ALL PRIVILEGES ON coworkhub.* TO 'coworkhub'@'localhost';
FLUSH PRIVILEGES;
```

### Opción B · Docker

Crea el contenedor `coworkhub-mysql` con la base, el usuario y la contraseña `coworkhub` (solo para desarrollo). Los datos quedan en el volumen `coworkhub-datos`.

Linux / macOS:

```bash
docker run -d --name coworkhub-mysql \
  -e MYSQL_DATABASE=coworkhub \
  -e MYSQL_USER=coworkhub \
  -e MYSQL_PASSWORD=coworkhub \
  -e MYSQL_ROOT_PASSWORD=root \
  -e TZ=America/Bogota \
  -p 3306:3306 \
  -v coworkhub-datos:/var/lib/mysql \
  mysql:8.4
```

Windows (PowerShell o CMD), en una sola línea:

```powershell
docker run -d --name coworkhub-mysql -e MYSQL_DATABASE=coworkhub -e MYSQL_USER=coworkhub -e MYSQL_PASSWORD=coworkhub -e MYSQL_ROOT_PASSWORD=root -e TZ=America/Bogota -p 3306:3306 -v coworkhub-datos:/var/lib/mysql mysql:8.4
```

`-e TZ=America/Bogota` hace que `CURDATE()` de MySQL use la misma fecha que el equipo; sin esa variable, el contenedor usa UTC.

La primera vez tarda unos segundos: espere a que `docker logs coworkhub-mysql` muestre `ready for connections`.

| Para… | Comando |
|---|---|
| Ver si está corriendo | `docker ps` |
| Detenerlo y volver a iniciarlo | `docker stop coworkhub-mysql` · `docker start coworkhub-mysql` |
| Abrir la consola de MySQL (contraseña `coworkhub`) | `docker exec -it coworkhub-mysql mysql -u coworkhub -p coworkhub` |
| Borrarlo, con todos sus datos | `docker rm -f coworkhub-mysql` y después `docker volume rm coworkhub-datos` |

Si el puerto 3306 ya está ocupado, use `-p 3307:3306` y cambie el puerto en `spring.datasource.url`.

## 2. Ejecutar el proyecto

Con la base de datos corriendo:

```bash
mvn spring-boot:run
```

Con `spring.jpa.hibernate.ddl-auto=create`, **cada arranque borra las tablas, las crea de nuevo y ejecuta `src/main/resources/import.sql`**: siempre se empieza con los mismos datos de prueba.

| Qué | Dirección |
|---|---|
| **Frontend** | http://localhost:8080/ |
| **Swagger UI** | http://localhost:8080/doc/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Estado del servicio | http://localhost:8080/actuator/health → `{"status":"UP"}` |
| Fecha y hora de la aplicación | http://localhost:8080/actuator/info |

### Frontend

No necesita instalación aparte: está en `src/main/resources/static` y lo sirve la misma aplicación. Abra http://localhost:8080/, inicie sesión con un usuario de prueba y verá las pestañas según su rol:

- **Disponibilidad:** buscar salas libres por sede, fecha, rango horario y capacidad, y reservar con servicios adicionales.
- **Reservas / Mis reservas:** listado; el personal confirma, completa y cancela; el miembro cancela las suyas.
- **Consumo:** horas incluidas, usadas, restantes y excedentes del mes.
- **Miembros** (personal): buscar por nombre y estado, registrar, suspender y reactivar.
- **Catálogos:** sedes, salas, planes y servicios; el ADMIN puede crear sedes.

## 3. Variables de entorno y configuración

Todas tienen un valor por defecto para desarrollo. Spring Boot permite sobrescribir cualquier propiedad con una variable de entorno.

| Variable | Propiedad | Por defecto | Descripción |
|---|---|---|---|
| `SPRING_DATASOURCE_URL` | `spring.datasource.url` | `jdbc:mysql://localhost:3306/coworkhub` | URL de MySQL |
| `SPRING_DATASOURCE_USERNAME` | `spring.datasource.username` | `coworkhub` | Usuario de MySQL |
| `SPRING_DATASOURCE_PASSWORD` | `spring.datasource.password` | `coworkhub` | Contraseña de MySQL |
| `COWORKHUB_JWT_SECRET` | `app.jwt.secret` | clave de desarrollo | Secreto HS256 (mínimo 32 caracteres) |
| `APP_JWT_EXPIRATION_MINUTES` | `app.jwt.expiration-minutes` | `60` | Vigencia del token |
| `APP_RELOJ_MODO` | `app.reloj.modo` | `demo` | `demo` o `sistema` (ver abajo) |
| `APP_RELOJ_HORA_DEMO` | `app.reloj.hora-demo` | `08:00` | Hora fija del modo demo |

Si la configuración no es válida (secreto corto, modo de reloj desconocido), la aplicación no arranca y el mensaje dice qué corregir (`AppSettingsValidator`, `@PostConstruct`).

### El reloj de la aplicación (`app.reloj.modo`)

Las reglas RN-03 y RN-08 dependen de "ahora". La aplicación inyecta un `java.time.Clock` en lugar de llamar a `LocalDateTime.now()`:

- **`demo`** (por defecto): "ahora" queda fijo en **la fecha de hoy según MySQL a las 08:00**. Es la misma fecha con la que `import.sql` calcula las reservas (`CURDATE()`), así que los 14 escenarios de Postman dan siempre el mismo resultado, a cualquier hora en que se ejecuten.
- **`sistema`**: usa la hora real del equipo.

El vencimiento del JWT siempre usa el reloj real.

## 4. Usuarios de prueba

| Usuario | Contraseña | Rol | Miembro |
|---|---|---|---|
| `admin` | `Admin123*` | ADMIN | — |
| `recepcion` | `Recepcion123*` | RECEPTIONIST | — |
| `ana` | `Ana123*` | MEMBER | #1 Ana Gómez (plan Básico) |
| `carlos` | `Carlos123*` | MEMBER | #2 Carlos Ruiz (plan Profesional) |

Miembros sin cuenta (el personal reserva a su nombre): #3 Laura Méndez (Empresarial), #4 Jorge Pérez (**suspendido**) y #5 Sofía Rincón (Profesional). Las contraseñas están guardadas con BCrypt.

Para usar Swagger: ejecute `POST /auth/login`, copie el `token` y péguelo en el botón **Authorize**.

## 5. Roles

| Rol | Qué puede hacer |
|---|---|
| `ADMIN` | Todo. Es el único que crea, modifica o elimina catálogos. |
| `RECEPTIONIST` | Gestiona los miembros y todas las reservas. |
| `MEMBER` | Consulta catálogos y disponibilidad. Crea, ve, modifica y cancela **solo sus** reservas, y ve **solo su** consumo. Si pide datos de otro miembro recibe 403. |

Los permisos se declaran con `@PreAuthorize` en los controladores; el dueño del recurso se comprueba con el bean `@ownership` (`OwnershipEvaluator`).

## 6. Endpoints

Salvo los públicos, todos llevan `Authorization: Bearer <token>`. El detalle, con ejemplos y respuestas de error, está en Swagger UI.

| Grupo | Endpoints |
|---|---|
| Autenticación | `POST /auth/login` (público) · `GET /auth/perfil` · `GET /actuator/health` (público) |
| Catálogos (RF-01) | `/api/sedes`, `/api/salas` (`?sedeId=`), `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes`: `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| Miembros (RF-02, RF-10) | `GET /api/miembros?nombre=&estado=` · `GET/PUT/DELETE /api/miembros/{id}` · `POST /api/miembros` · `PATCH /{id}/suspender` · `PATCH /{id}/activar` · `GET /{id}/consumo?mes=yyyy-MM` |
| Disponibilidad (RF-03) | `GET /api/disponibilidad?sedeId=&fecha=&horaInicio=&horaFin=` (+ `capacidadMinima`, `equipamientoIds`) |
| Reservas (RF-04 a RF-09) | `POST /api/reservas` · `GET /api/reservas/{id}` · `GET /api/reservas?miembroId=` · `?salaId=&fecha=` · `?estado=` · `POST/DELETE /{id}/servicios[/{servicioId}]` · `POST /{id}/confirmar` · `/cancelar` · `/completar` |

Respuestas: `200`/`201` éxito (`DELETE` responde 200 sin cuerpo), `400` datos inválidos, `401` sin token o token alterado/vencido, `403` sin permiso, `404` no existe, `409` regla de negocio o duplicado. Todo error tiene el mismo cuerpo:

```json
{"error": "La sala ya está reservada en ese horario", "codigo": "RN-01", "timestamp": "2030-06-03T13:00:00Z"}
```

## 7. Reglas de negocio

| Código | Regla | Dónde |
|---|---|---|
| RN-01 | Sin cruces de reservas PENDING/CONFIRMED, ni con solicitudes simultáneas | `BookingRepository.existsOverlap` + `RoomRepository.findByIdForUpdate` (bloqueo pesimista) |
| RN-02 | 30 min a 8 h, múltiplos de 30 min, el mismo día | `BookingPolicy.validateDuration` |
| RN-03 | Horario de la sede, futura y con 1 h de anticipación | `BookingPolicy.validateSchedule` |
| RN-04 | Sala activa y asistentes ≤ capacidad | `BookingPolicy.validateRoom` |
| RN-05 | Solo reserva un miembro ACTIVE | `BookingPolicy.validateMember` |
| RN-06 | Máximo de reservas activas futuras del plan | `BookingPolicy.validateActiveBookings` |
| RN-07 | Costo: horas incluidas gratis, excedentes con descuento, servicios con precio guardado | `BookingCostCalculator`, `BookingItem.appliedUnitPrice` |
| RN-08 | Cancelación: ≥ 24 h sin cargo; 24–2 h, 50 % de la sala; < 2 h no se puede | `BookingPolicy.cancellationFee` |
| RN-09 | Transiciones de estado válidas | `BookingStatus.canTransitionTo` |
| RN-10 | Servicios solo en PENDING | `BookingPolicy.validateServicesEditable` |
| RN-11 | Unicidad de documento, email, usuario, sala por sede y nombres de catálogo | Servicios + restricciones `unique` |
| RN-12 | No se elimina nada en uso | Servicios (`exists...`) |
| RN-13 | Cada rol solo hace lo suyo | `@PreAuthorize` + `OwnershipEvaluator` |

**Decisiones de diseño**

- **Solicitudes simultáneas (RN-01):** la reserva se crea en una transacción `READ_COMMITTED` que primero bloquea la fila de la sala con `SELECT … FOR UPDATE`. La segunda solicitud espera a que la primera termine y, al revisar el cruce, ya ve la reserva guardada: responde 409 RN-01.
- **Consumo de horas:** cuentan las reservas PENDING, CONFIRMED y COMPLETED del mes. Una reserva cancelada con 24 h o más devuelve sus horas; una cancelada tarde (con cargo) las sigue consumiendo, porque RN-08 solo devuelve las horas en el primer caso.
- **Cargo de cancelación:** es el 50 % del **costo de la sala** (`roomCost`), no del total con servicios.

## 8. Pruebas

```bash
mvn test
```

Las pruebas usan H2 en memoria (no necesitan MySQL):

- `BookingPolicyTest`: RN-02, RN-03, RN-04, RN-05, RN-06, RN-08 (30 h, 24 h, 5 h, 2 h, 1 h), RN-09 y RN-10 con un `Clock` fijo.
- `BookingCostCalculatorTest`: cálculo de RN-07.
- `ReservaServiceIntegrationTest`: escenarios 1, 2, 3, 8 y **13 con dos hilos simultáneos**.
- `SecurityHttpTest`: escenarios 9, 10, 12 y 14 sobre el servidor real (401, 403, 400).
- `OpenApiExportTest`: genera `docs/openapi.json` desde la aplicación, así la especificación entregada siempre coincide con el código.

### Colección de Postman (14 escenarios)

1. Importe `docs/CoWorkHub.postman_collection.json` en Postman (o Insomnia).
2. **Reinicie la aplicación** (para que `import.sql` deje los datos iniciales) con `app.reloj.modo=demo`.
3. Ejecute la colección completa (**Run collection**). La carpeta *00 Preparación* lee la fecha de la aplicación e inicia sesión con los cuatro usuarios; luego corren los 14 escenarios con sus pruebas automáticas.

| # | Escenario | Resultado |
|---|---|---|
| 1 | Reservar una sala libre con 2 servicios | `201` con el costo calculado |
| 2 | Reservar en un horario que se cruza | `409` `RN-01` |
| 3 | Reservar de 10:00 a 11:00 cuando otra va de 09:00 a 10:00 | `201` |
| 4 | Reservar 45 min, o fuera del horario de la sede | `409` |
| 5 | Cancelar con 30 h de anticipación | `200`, cargo 0 |
| 6 | Cancelar con 5 h de anticipación | `200`, cargo del 50 % |
| 7 | Cancelar con 1 h de anticipación | `409` |
| 8 | Confirmar una reserva cancelada | `409` |
| 9 | Un miembro consulta la reserva de otro | `403` |
| 10 | Endpoint protegido sin token, o con token alterado | `401` |
| 11 | Eliminar una sala con reservas futuras | `409` |
| 12 | Crear una sede sin nombre | `400` |
| 13 | Dos solicitudes simultáneas para la misma sala y horario | Una `201` y la otra `409` |
| 14 | Listar miembros con `?estado=SUSPENDED` | `200` solo con los suspendidos |

**Escenario 13:** Postman ejecuta las solicitudes en orden, no a la vez. Para enviarlas realmente en paralelo:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\escenario13.ps1
```

(o `bash scripts/escenario13.sh`). La prueba automática `ReservaServiceIntegrationTest#escenario13_dosSolicitudesSimultaneasSoloUnaSeCrea` también lo verifica.

### Exportar `docs/openapi.json`

Se genera solo al ejecutar `mvn test` (prueba `OpenApiExportTest`). También se puede exportar con la aplicación corriendo:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\exportar-openapi.ps1
```

o `curl http://localhost:8080/v3/api-docs -o docs/openapi.json`.

## 9. Estructura del proyecto

```
src/main/java/com/coworkhub
├── config/                 Clock (@Qualifier/@Primary), PasswordEncoder, OpenAPI, validación @PostConstruct
├── presentation/
│   ├── controller/         Controladores REST (rutas en español) con @PreAuthorize y anotaciones OpenAPI
│   └── advice/             @RestControllerAdvice y cuerpo de error único
├── business/
│   ├── dto/                DTO de entrada (@Valid) y de salida como record
│   ├── service/            Interfaces de servicio
│   ├── service/impl/       Implementaciones (@Transactional)
│   ├── support/            Reglas de reserva, costo y consumo
│   └── exception/          Excepciones de negocio
├── persistence/
│   ├── entity/             Entidades JPA y enums (tablas en inglés)
│   └── repository/         Spring Data JPA (consultas derivadas, @EntityGraph, bloqueo)
└── security/               JWT, OwnershipEvaluator, manejadores 401/403
src/main/resources
├── application.properties
├── import.sql              Datos de prueba
└── static/                 Frontend (HTML, CSS, JS)
docs/                       Colección de Postman y openapi.json
scripts/                    Escenario 13 y exportación de OpenAPI
```

### Qué se ve de cada módulo

| Módulo | Evidencia en el código |
|---|---|
| 01 Spring Boot | Starters, DTO como `record`, `Optional` y streams, inyección por constructor, Actuator |
| 02 Dependencias y beans | Servicios interfaz + implementación; `AppConfig` y `ClockConfig` con `@Bean`; `@Value`; `@Qualifier("systemClock")` y `@Primary`; `AppSettingsValidator` con `@PostConstruct` |
| 03 JPA | Entidades anotadas; repositorios con consultas derivadas (`existsByLocation_IdAndNameIgnoreCase`, `countByMember_IdAndStatusInAndStartTimeAfter`…) |
| 04 Base de datos y relaciones | MySQL en `application.properties`; lado dueño en `Room`, `Member`, `Booking`, `BookingItem`; `LAZY` en colecciones; `cascade` + `orphanRemoval` en `Booking.items` y `Member.userAccount`; `import.sql`; `@EntityGraph` contra N+1 |
| 05 API REST | Capas presentation → business → persistence; `@Valid`; DTO de salida; `@Transactional` en escrituras |
| 06 Swagger | Grupos, descripciones, respuestas de error con ejemplos, botón Authorize, `openapi.json` |
| 07 Excepciones | `BusinessRuleException` y demás en la capa de negocio; `GlobalExceptionHandler`; ninguna regla responde 500 |
| 08 Seguridad | Commit con HTTP Basic y después JWT stateless; BCrypt; `@PreAuthorize` por rol y dueño; 401/403 con el cuerpo de error |

Historial de commits por fase: `git log --oneline`.

## 10. Evidencias de funcionamiento

Capturas en [`docs/evidencias/`](docs/evidencias/), tomadas con la aplicación corriendo contra MySQL 8:

| # | Evidencia | Archivo |
|---|---|---|
| 1 | Conexión a MySQL al arrancar (dialecto y versión 8.0) | `01-conexion-mysql.jpg` |
| 2 | Arranque con `Started CoWorkHubApplication` en el puerto 8080 | `02-arranque-aplicacion.jpg` |
| 3 | Arranque en modo demo (reloj fijo y configuración validada) | `02b-arranque-reloj-demo.jpg` |
| 4 | Swagger UI con grupos, contacto y botón Authorize | `03-swagger-ui.jpg` |
| 5 | Endpoints de disponibilidad y reservas en Swagger | `04-swagger-endpoints-reservas.jpg` |
| 6 | `mvn test`: 38 pruebas, 0 fallos, BUILD SUCCESS | `05-pruebas-mvn-test-build-success.jpg` |
| 7 | Frontend: inicio de sesión | `06-frontend-login.jpg` |
| 8 | Frontend: salas libres de una sede | `07-frontend-disponibilidad.jpg` |
| 9 | Frontend: nueva reserva con servicios adicionales | `08-frontend-nueva-reserva.jpg` |
| 10 | Frontend: reserva creada con su costo | `09-frontend-reserva-creada.jpg` |
| 11 | Frontend: un miembro ve solo sus reservas | `10-frontend-mis-reservas-miembro.jpg` |
| 12 | Frontend: consumo mensual de horas | `11-frontend-consumo.jpg` |
| 13 | Frontend: la recepcionista ve y gestiona todas las reservas | `12-frontend-reservas-recepcion.jpg` |
| 14 | Frontend: gestión de miembros (incluye uno suspendido) | `13-frontend-miembros-recepcion.jpg` |
| 15 | Postman: los 14 escenarios en verde | `14-postman-14-escenarios-resumen.jpg` |
| 16 | Postman: 47 pruebas aprobadas, 0 fallidas | `15-postman-47-pruebas-ok.jpg` |

## 11. Examen: incidencias de las salas

Permite reportar una incidencia sobre una reserva y consultar las incidencias de cada sala y cuántas hay de cada tipo.

**Modelo:** `Incident` (`incidents`): `type`, `description`, `createdAt`, relación 1 → 1 con `Booking` (`booking_id` único). La sala y el miembro se obtienen de la reserva. `IncidentType`: `EQUIPMENT`, `CLEANING`, `NOISE`, `OTHER`.

| Método | Ruta | Acceso | Qué hace |
|---|---|---|---|
| `POST` | `/api/reservas/{id}/incidencia` | `MEMBER` (solo si la reserva es suya) | Registra la incidencia (`201`) |
| `GET` | `/api/salas/{id}/incidencias` | `ADMIN`, `RECEPTIONIST` | Lista las incidencias de la sala |
| `GET` | `/api/salas/{id}/incidencias/resumen` | `ADMIN`, `RECEPTIONIST` | Total de la sala y cantidad por tipo |

| Regla | Dónde |
|---|---|
| **EX-01** Solo sobre reservas `CONFIRMED` o `COMPLETED` | `IncidenciaServiceImpl.reportar` |
| **EX-02** Una incidencia por reserva | `IncidenciaServiceImpl.reportar` + restricción única de `incidents.booking_id` |
| `tipo` obligatorio, `descripcion` obligatoria y hasta 500 caracteres | `IncidenciaRequest` (`@NotNull`, `@NotBlank`, `@Size`) |
| `createdAt` lo asigna el sistema con el `Clock` | `IncidenciaServiceImpl.reportar` |

**Datos de ejemplo** (`import.sql`): 3 incidencias (2 en la Sala Panachi, 1 en el Escritorio Flex 2) y la reserva 16, de Ana y cancelada, para probar EX-01.

**Pruebas:** carpeta *Examen - Incidencias* de la colección de Postman (8 escenarios) y `IncidenciaHttpTest`.
