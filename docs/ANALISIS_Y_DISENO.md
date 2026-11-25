# CoWorkHub · Análisis y diseño

Documento de análisis del proyecto: alcance, actores, casos de uso, glosario, modelo entidad-relación, trazabilidad y supuestos.

**Contenido**

1. [Alcance](#1-alcance)
2. [Actores](#2-actores)
3. [Casos de uso](#3-casos-de-uso)
4. [Glosario](#4-glosario)
5. [Modelo entidad-relación](#5-modelo-entidad-relación)
6. [Arquitectura](#6-arquitectura)
7. [Trazabilidad](#7-trazabilidad)
8. [Supuestos y decisiones](#8-supuestos-y-decisiones)

---

## 1. Alcance

**Objetivo.** Gestionar una red de coworking: sedes, salas, planes de membresía, miembros y reservas. El sistema evita reservas duplicadas, controla las horas que consume cada miembro, cobra las cancelaciones con una regla uniforme y limita lo que cada usuario puede ver y hacer según su rol.

**Incluye**

| Área | Qué cubre |
|---|---|
| Catálogos | CRUD de sedes, salas (con equipamiento), equipamiento, servicios adicionales y planes (RF-01) |
| Miembros | Registro del miembro junto con su usuario, consulta, filtros, actualización, suspensión, reactivación, eliminación (RF-02) y consumo mensual (RF-10) |
| Disponibilidad | Salas libres de una sede por fecha, rango horario, capacidad y equipamiento (RF-03) |
| Reservas | Crear con servicios y costo (RF-04), consultar y listar (RF-05), agregar o quitar servicios (RF-06), confirmar (RF-07), cancelar con cargo (RF-08), completar (RF-09) |
| Seguridad | Inicio de sesión con JWT de 60 min (RF-11), permisos por rol y por dueño (RF-12), perfil (RF-14) |
| Plataforma | Swagger UI (RF-13), estado del servicio (RF-15), frontend web, datos de prueba |

**No incluye** (fuera del alcance del enunciado)

- Pagos en línea ni facturación: los costos y cargos se calculan y se guardan, pero no se cobran.
- Notificaciones (correo, SMS) y recordatorios.
- Recuperación de contraseña, registro público de usuarios o refresh tokens.
- Reservas recurrentes, listas de espera o modificación del horario de una reserva existente (para cambiar el horario se cancela y se crea otra).
- Varias zonas horarias: todas las horas son locales de la sede.

---

## 2. Actores

| Actor | Tipo | Descripción | Puede |
|---|---|---|---|
| **ADMIN** | Humano, con cuenta | Administrador del coworking | Todo. Es el único que crea, modifica o elimina catálogos |
| **RECEPTIONIST** | Humano, con cuenta | Personal de recepción | Gestionar miembros y todas las reservas (confirmar, completar, cancelar, reservar a nombre de cualquiera) |
| **MEMBER** | Humano, con cuenta | Cliente con un plan | Ver catálogos y disponibilidad; crear, ver, modificar (servicios) y cancelar **solo sus** reservas; ver **solo su** consumo |
| **Miembro sin cuenta** | Humano, sin cuenta | Cliente registrado que no usa la API | No inicia sesión; el personal reserva a su nombre |
| **Visitante** | Humano, sin token | Cualquiera | Iniciar sesión, ver el estado del servicio y la documentación |
| **Reloj del sistema** | Sistema | Fuente de "ahora" (`Clock`) | Determina anticipación (RN-03), reservas futuras (RN-06) y cargo de cancelación (RN-08) |

Los empleados (ADMIN y RECEPTIONIST) tienen cuenta pero **no son miembros**: no tienen plan, no reservan a su nombre ni consumen horas.

---

## 3. Casos de uso

```mermaid
flowchart LR
    V([Visitante])
    M([MEMBER])
    R([RECEPTIONIST])
    A([ADMIN])

    subgraph Sistema CoWorkHub
        CU01[CU-01 Iniciar sesión]
        CU02[CU-02 Consultar perfil]
        CU03[CU-03 Gestionar catálogos]
        CU04[CU-04 Consultar catálogos]
        CU05[CU-05 Registrar miembro]
        CU06[CU-06 Gestionar miembros]
        CU07[CU-07 Consultar consumo]
        CU08[CU-08 Consultar disponibilidad]
        CU09[CU-09 Crear reserva]
        CU10[CU-10 Consultar reservas]
        CU11[CU-11 Modificar servicios]
        CU12[CU-12 Confirmar reserva]
        CU13[CU-13 Cancelar reserva]
        CU14[CU-14 Completar reserva]
    end

    V --> CU01
    M --> CU02 & CU04 & CU07 & CU08 & CU09 & CU10 & CU11 & CU13
    R --> CU02 & CU04 & CU05 & CU06 & CU07 & CU08 & CU09 & CU10 & CU11 & CU12 & CU13 & CU14
    A --> CU03 & CU05 & CU06 & CU12 & CU14
```

ADMIN puede hacer además todo lo de RECEPTIONIST (en el diagrama se muestran solo sus casos exclusivos para no repetir flechas).

### Resumen

| CU | Nombre | Actores | RF | Reglas |
|---|---|---|---|---|
| CU-01 | Iniciar sesión | Visitante | RF-11 | — |
| CU-02 | Consultar perfil | Autenticado | RF-14 | — |
| CU-03 | Gestionar catálogos | ADMIN | RF-01 | RN-11, RN-12 |
| CU-04 | Consultar catálogos | Autenticado | RF-01 | — |
| CU-05 | Registrar miembro | ADMIN, RECEPTIONIST | RF-02 | RN-11 |
| CU-06 | Gestionar miembros (listar, actualizar, suspender, reactivar, eliminar) | ADMIN, RECEPTIONIST | RF-02 | RN-11, RN-12 |
| CU-07 | Consultar consumo mensual | Personal; MEMBER solo el suyo | RF-10 | RN-07, RN-13 |
| CU-08 | Consultar disponibilidad | Autenticado | RF-03 | RN-01, RN-04 |
| CU-09 | Crear reserva | Personal; MEMBER solo a su nombre | RF-04 | RN-01 a RN-07, RN-13 |
| CU-10 | Consultar reservas | Personal; MEMBER solo las suyas | RF-05 | RN-13 |
| CU-11 | Agregar o quitar servicios | Personal; MEMBER solo las suyas | RF-06 | RN-07, RN-10, RN-13 |
| CU-12 | Confirmar reserva | ADMIN, RECEPTIONIST | RF-07 | RN-09 |
| CU-13 | Cancelar reserva | Personal; MEMBER solo las suyas | RF-08 | RN-08, RN-09, RN-13 |
| CU-14 | Completar reserva | ADMIN, RECEPTIONIST | RF-09 | RN-09 |

### CU-09 · Crear reserva (detalle)

| | |
|---|---|
| **Actor** | MEMBER (a su nombre) o RECEPTIONIST/ADMIN (a nombre de cualquier miembro) |
| **Precondiciones** | Token válido. La sala y el miembro existen |
| **Entrada** | `miembroId` (opcional para MEMBER), `salaId`, `inicio`, `fin`, `asistentes`, `servicios[]` |
| **Flujo principal** | 1. El sistema bloquea la fila de la sala. 2. Valida duración (RN-02), horario y anticipación (RN-03), sala activa y capacidad (RN-04), miembro activo (RN-05), límite del plan (RN-06) y cruce de horarios (RN-01). 3. Calcula el costo de la sala con las horas incluidas y excedentes (RN-07). 4. Agrega los servicios con su precio vigente. 5. Guarda la reserva en estado PENDING y responde **201** con el costo |
| **Flujos alternativos** | Regla violada → **409** con el código RN. Datos faltantes → **400**. Sala o miembro inexistente → **404**. MEMBER reservando a nombre de otro → **403** |
| **Postcondición** | La sala queda ocupada en ese rango para cualquier otra solicitud |

```mermaid
sequenceDiagram
    actor U as Usuario
    participant C as ReservaController
    participant S as ReservaServiceImpl
    participant P as BookingPolicy
    participant K as BookingCostCalculator
    participant DB as MySQL

    U->>C: POST /api/reservas + JWT
    C->>C: @PreAuthorize (@ownership.canBookFor)
    C->>S: crear(request)
    S->>DB: SELECT sala ... FOR UPDATE (bloqueo)
    S->>P: RN-02, RN-03, RN-04, RN-05
    S->>DB: contar reservas activas futuras (RN-06)
    S->>DB: ¿existe cruce? (RN-01)
    alt viola una regla
        S-->>C: BusinessRuleException(RN-xx)
        C-->>U: 409 {error, codigo, timestamp}
    else todo bien
        S->>K: costo de la sala (RN-07)
        S->>DB: INSERT booking + booking_items
        S-->>C: ReservaResponse
        C-->>U: 201 con el costo
    end
```

### CU-13 · Cancelar reserva (detalle)

| | |
|---|---|
| **Actor** | Dueño de la reserva (MEMBER) o personal |
| **Precondiciones** | La reserva está PENDING o CONFIRMED |
| **Flujo principal** | 1. Verifica la transición a CANCELLED (RN-09). 2. Calcula la anticipación contra "ahora": ≥ 24 h → cargo 0; entre 24 h y 2 h → 50 % del costo de la sala. 3. Guarda CANCELLED con el cargo y responde **200** |
| **Flujos alternativos** | < 2 h o ya empezó → **409 RN-08**. Ya cancelada o completada → **409 RN-09**. Reserva de otro miembro → **403** |

---

## 4. Glosario

| Término | Definición |
|---|---|
| **Sede** (`Location`) | Local físico del coworking, con dirección y horario de apertura y cierre |
| **Sala** (`Room`) | Espacio reservable de una sede: sala de reuniones, oficina privada o escritorio. Tiene capacidad, tarifa por hora y equipamiento |
| **Equipamiento** (`Equipment`) | Recurso fijo de una sala: proyector, TV, tablero, videoconferencia |
| **Servicio adicional** (`AdditionalService`) | Extra que se agrega a una reserva y se cobra por cantidad: café, impresiones, parqueadero |
| **Plan de membresía** (`MembershipPlan`) | Lo que contrata el miembro: horas incluidas al mes, descuento sobre horas excedentes y máximo de reservas activas |
| **Miembro** (`Member`) | Cliente del coworking con un plan. Puede tener o no cuenta |
| **Cuenta** (`UserAccount`) | Usuario y contraseña (BCrypt) para iniciar sesión, con un rol |
| **Reserva** (`Booking`) | Uso de una sala por un miembro en un rango de fecha y hora |
| **Detalle de reserva** (`BookingItem`) | Servicio adicional dentro de una reserva, con cantidad y precio aplicado |
| **Reserva activa** | Reserva en estado PENDING o CONFIRMED: ocupa la sala |
| **Reserva activa futura** | Reserva activa que todavía no empieza; cuenta para el límite del plan (RN-06) |
| **Cruce (solapamiento)** | Dos reservas activas de la misma sala cuyos rangos se superponen: `inicioA < finB` y `finA > inicioB` |
| **Horas incluidas** | Horas del plan que no se cobran en el mes |
| **Horas usadas** | Horas de las reservas del miembro que empiezan en el mes y consumen plan |
| **Horas excedentes** | Horas que superan las incluidas; se cobran con el descuento del plan |
| **Costo de la sala** (`roomCost`) | Horas excedentes × tarifa × (1 − descuento) |
| **Costo de servicios** (`servicesCost`) | Σ cantidad × precio aplicado |
| **Cargo de cancelación** (`cancellationFee`) | Lo que se cobra al cancelar: 0 o 50 % del costo de la sala |
| **Precio aplicado** (`appliedUnitPrice`) | Precio del servicio en el momento de agregarlo; no cambia si después cambia el precio del catálogo |
| **Anticipación** | Tiempo entre "ahora" y el inicio de la reserva |
| **JWT** | Token firmado (HS256) que identifica al usuario, su rol y su `memberId`; vence en 60 min |
| **Dueño del recurso** | El miembro al que pertenece una reserva o un consumo |
| **RN / RF** | Regla de negocio / Requisito funcional del enunciado |

---

## 5. Modelo entidad-relación

```mermaid
erDiagram
    LOCATIONS ||--o{ ROOMS : "tiene"
    ROOMS }o--o{ EQUIPMENT : "room_equipment"
    MEMBERSHIP_PLANS ||--o{ MEMBERS : "contratan"
    MEMBERS |o--o| USER_ACCOUNTS : "inicia sesión con"
    MEMBERS ||--o{ BOOKINGS : "reserva"
    ROOMS ||--o{ BOOKINGS : "se reserva en"
    BOOKINGS ||--o{ BOOKING_ITEMS : "incluye"
    ADDITIONAL_SERVICES ||--o{ BOOKING_ITEMS : "se usa en"

    LOCATIONS {
        bigint id PK
        varchar name
        varchar city
        varchar address
        time opening_time
        time closing_time
    }
    ROOMS {
        bigint id PK
        varchar name "UK con location_id"
        enum type "MEETING_ROOM, PRIVATE_OFFICE, DESK"
        int capacity
        decimal hourly_rate "10,2"
        bit active
        bigint location_id FK
    }
    EQUIPMENT {
        bigint id PK
        varchar name UK
    }
    ROOM_EQUIPMENT {
        bigint room_id PK,FK
        bigint equipment_id PK,FK
    }
    MEMBERSHIP_PLANS {
        bigint id PK
        varchar name UK
        int included_hours_per_month
        decimal overage_discount "5,2 porcentaje"
        int max_active_bookings
    }
    MEMBERS {
        bigint id PK
        varchar document_number UK
        varchar full_name
        varchar email UK
        enum status "ACTIVE, SUSPENDED"
        bigint plan_id FK
        bigint user_account_id FK,UK "opcional"
    }
    USER_ACCOUNTS {
        bigint id PK
        varchar username UK
        varchar password "BCrypt"
        enum role "ADMIN, RECEPTIONIST, MEMBER"
    }
    BOOKINGS {
        bigint id PK
        bigint room_id FK
        bigint member_id FK
        datetime start_time
        datetime end_time
        int attendees
        enum status "PENDING, CONFIRMED, COMPLETED, CANCELLED"
        decimal room_cost
        decimal services_cost
        decimal total_cost
        decimal cancellation_fee
    }
    ADDITIONAL_SERVICES {
        bigint id PK
        varchar name UK
        decimal unit_price
    }
    BOOKING_ITEMS {
        bigint id PK
        bigint booking_id FK
        bigint additional_service_id FK
        int quantity
        decimal applied_unit_price
    }
```

### Relaciones y su configuración JPA

| Relación | Cardinalidad | Lado dueño (tiene la FK) | Configuración |
|---|---|---|---|
| Sede – Sala | 1 : N | `Room.location` | `@ManyToOne(LAZY, optional=false)`; inverso `Location.rooms` con `mappedBy` |
| Sala – Equipamiento | N : M | `Room.equipment` | `@ManyToMany(LAZY)` + `@JoinTable(room_equipment)` |
| Plan – Miembro | 1 : N | `Member.plan` | `@ManyToOne(LAZY, optional=false)`; inverso `MembershipPlan.members` |
| Miembro – Cuenta | 1 : 1 (opcional en ambos lados) | `Member.userAccount` | `@OneToOne(cascade=ALL, orphanRemoval=true, LAZY)`, FK `unique` y nullable |
| Miembro – Reserva | 1 : N | `Booking.member` | `@ManyToOne(LAZY, optional=false)` |
| Sala – Reserva | 1 : N | `Booking.room` | `@ManyToOne(LAZY, optional=false)` |
| Reserva – Detalle | 1 : N (composición) | `BookingItem.booking` | `@OneToMany(mappedBy, cascade=ALL, orphanRemoval=true)` en `Booking.items` |
| Servicio – Detalle | 1 : N | `BookingItem.service` | `@ManyToOne(LAZY, optional=false)` |

### Restricciones

| Tipo | Dónde | Regla |
|---|---|---|
| Único | `members.document_number`, `members.email`, `user_accounts.username`, `equipment.name`, `additional_services.name`, `membership_plans.name` | RN-11 |
| Único compuesto | `rooms (location_id, name)` | RN-11: nombre único dentro de la sede |
| Único compuesto | `booking_items (booking_id, additional_service_id)` | Un servicio aparece una vez por reserva; si se repite se suma la cantidad |
| NOT NULL | Todos los atributos obligatorios del enunciado | Integridad |
| Enum como texto | `@Enumerated(EnumType.STRING)` | Legible en la base y en `import.sql` |
| Dinero | `BigDecimal` con `precision=10, scale=2` | Sin errores de redondeo de `double` |
| Índices | `bookings (room_id, start_time, end_time)` y `bookings (member_id, start_time)` | Rendimiento de la consulta de cruces y de consumo |

**Tipos de datos.** Horas de la sede: `LocalTime`. Fechas de reserva: `LocalDateTime` (hora local de la sede). Dinero y porcentajes: `BigDecimal`. Identificadores: `Long` autoincremental (`IDENTITY`).

---

## 6. Arquitectura

```mermaid
flowchart TB
    subgraph Cliente
        FE[Frontend HTML/CSS/JS]
        PM[Postman / Swagger / curl]
    end
    subgraph Seguridad
        F[Filtro JWT - OAuth2 Resource Server]
        PA["@PreAuthorize + @ownership"]
    end
    subgraph presentation
        CT[Controllers REST]
        AD["@RestControllerAdvice"]
    end
    subgraph business
        SV[Servicios: interfaz + impl, @Transactional]
        RL[BookingPolicy, BookingCostCalculator, MonthlyUsageCalculator]
        DTO[DTO record]
    end
    subgraph persistence
        RP[Repositorios Spring Data JPA]
        EN[Entidades JPA]
    end
    DB[(MySQL)]

    FE & PM --> F --> CT
    CT --> PA
    CT --> SV --> RL
    SV --> RP --> EN --> DB
    CT -. errores .-> AD
```

Cada capa solo conoce a la de abajo. Los controladores no tocan entidades: reciben y devuelven DTO. Las reglas de negocio viven en la capa `business` y lanzan excepciones propias que `GlobalExceptionHandler` traduce al cuerpo de error único.

---

## 7. Trazabilidad

### Requisitos funcionales

| RF | Caso de uso | Endpoint | Implementación | Verificación |
|---|---|---|---|---|
| RF-01 | CU-03, CU-04 | `/api/sedes`, `/api/salas`, `/api/equipamientos`, `/api/servicios-adicionales`, `/api/planes` | `SedeServiceImpl`, `SalaServiceImpl`, `EquipamientoServiceImpl`, `ServicioAdicionalServiceImpl`, `PlanServiceImpl` | Escenarios 11 y 12; `SecurityHttpTest` |
| RF-02 | CU-05, CU-06 | `/api/miembros` (+ `/suspender`, `/activar`) | `MiembroServiceImpl` | Escenario 14; `SecurityHttpTest` |
| RF-03 | CU-08 | `GET /api/disponibilidad` | `DisponibilidadServiceImpl.salasLibres` | Postman "Otros endpoints"; frontend |
| RF-04 | CU-09 | `POST /api/reservas` | `ReservaServiceImpl.crear` | Escenarios 1 a 4 y 13; `ReservaServiceIntegrationTest` |
| RF-05 | CU-10 | `GET /api/reservas/{id}`, `GET /api/reservas?…` | `ReservaServiceImpl.obtener`, `listar` | Escenario 9 |
| RF-06 | CU-11 | `POST /api/reservas/{id}/servicios`, `DELETE …/servicios/{servicioId}` | `ReservaServiceImpl.agregarServicio`, `quitarServicio` | Postman "Otros endpoints" |
| RF-07 | CU-12 | `POST /api/reservas/{id}/confirmar` | `ReservaServiceImpl.confirmar` | Escenario 8 |
| RF-08 | CU-13 | `POST /api/reservas/{id}/cancelar` | `ReservaServiceImpl.cancelar` + `BookingPolicy.cancellationFee` | Escenarios 5, 6 y 7; `BookingPolicyTest` |
| RF-09 | CU-14 | `POST /api/reservas/{id}/completar` | `ReservaServiceImpl.completar` | `BookingPolicyTest` (transiciones) |
| RF-10 | CU-07 | `GET /api/miembros/{id}/consumo` | `MiembroServiceImpl.consumo` + `MonthlyUsageCalculator` | Postman "Otros endpoints"; frontend |
| RF-11 | CU-01 | `POST /auth/login` | `AuthServiceImpl.autenticar` + `TokenService` | `SecurityHttpTest` |
| RF-12 | Todos | Todos los protegidos | `SecurityConfig`, `@PreAuthorize`, `OwnershipEvaluator` | Escenarios 9 y 10 |
| RF-13 | — | `/doc/swagger-ui.html`, `/v3/api-docs` | `OpenApiConfig` | `docs/openapi.json` |
| RF-14 | CU-02 | `GET /auth/perfil` | `AuthServiceImpl.perfil` | `SecurityHttpTest` |
| RF-15 | — | `GET /actuator/health` | Spring Boot Actuator | `SecurityHttpTest` |

### Reglas de negocio

| RN | Dónde se aplica | Error | Verificación |
|---|---|---|---|
| RN-01 | `BookingRepository.existsOverlap` + `RoomRepository.findByIdForUpdate` | 409 RN-01 | Escenarios 2, 3 y 13; `ReservaServiceIntegrationTest` |
| RN-02 | `BookingPolicy.validateDuration` | 409 RN-02 | Escenario 4; `BookingPolicyTest` |
| RN-03 | `BookingPolicy.validateSchedule` | 409 RN-03 | Escenario 4; `BookingPolicyTest` |
| RN-04 | `BookingPolicy.validateRoom` | 409 RN-04 | `BookingPolicyTest` |
| RN-05 | `BookingPolicy.validateMember` | 409 RN-05 | `BookingPolicyTest` |
| RN-06 | `BookingPolicy.validateActiveBookings` | 409 RN-06 | `BookingPolicyTest` |
| RN-07 | `BookingCostCalculator.roomCost`, `Booking.recalculateTotals`, `BookingItem.appliedUnitPrice` | — | Escenario 1; `BookingCostCalculatorTest` |
| RN-08 | `BookingPolicy.cancellationFee` | 409 RN-08 | Escenarios 5, 6 y 7; `BookingPolicyTest` |
| RN-09 | `BookingStatus.canTransitionTo` | 409 RN-09 | Escenario 8; `BookingPolicyTest` |
| RN-10 | `BookingPolicy.validateServicesEditable` | 409 RN-10 | `BookingPolicyTest` |
| RN-11 | Servicios (`existsBy…`) + restricciones `unique` | 409 RN-11 | — |
| RN-12 | Servicios (`existsBy…`) antes de eliminar | 409 RN-12 | Escenario 11 |
| RN-13 | `@PreAuthorize` + `OwnershipEvaluator` + `RestAccessDeniedHandler` | 403 RN-13 | Escenario 9; `SecurityHttpTest` |

---

## 8. Supuestos y decisiones

| # | Supuesto o decisión | Motivo |
|---|---|---|
| S-01 | "Ahora" viene de un `Clock` inyectado. Con `app.reloj.modo=demo` queda fijo en la fecha de hoy de MySQL a las 08:00 | Los escenarios 5 a 7 dependen de la hora: así dan siempre el mismo resultado |
| S-02 | El token JWT usa siempre el reloj real | Que el token venza de verdad a los 60 min aunque el negocio use el reloj de demo |
| S-03 | Las reservas empiezan en punto o a la media hora | RN-02 exige múltiplos de 30 min; se aplica también al inicio |
| S-04 | Las horas de un mes son las de las reservas que **empiezan** en ese mes | Una reserva no cruza de día (RN-02), así que tampoco cruza de mes |
| S-05 | Consumen horas las reservas PENDING, CONFIRMED y COMPLETED, y las CANCELLED con cargo | RN-08 solo devuelve las horas al cancelar con 24 h o más |
| S-06 | El cargo de cancelación es el 50 % del **costo de la sala**, no del total con servicios | Así lo dice RN-08 |
| S-07 | El costo de la sala se calcula al crear la reserva y no se recalcula si después cambian otras reservas | El precio acordado no cambia después de reservar |
| S-08 | Agregar o quitar servicios recalcula solo el costo de servicios y el total | RF-06 |
| S-09 | Si se agrega un servicio que ya estaba en la reserva, se suma la cantidad | Evita detalles duplicados |
| S-10 | Un MEMBER puede omitir `miembroId` al reservar; se usa el suyo. Si envía el de otro → 403 | "Solo a su nombre" |
| S-11 | `GET /api/reservas` usa un filtro: `miembroId`, `salaId + fecha` o `estado`. Sin filtro, el personal ve todas | "Lista con un filtro" |
| S-12 | Si el rango de disponibilidad está fuera del horario de la sede, la respuesta es una lista vacía | No hay salas libres cuando la sede está cerrada |
| S-13 | Completar una reserva no exige que ya haya terminado | El enunciado no lo pide; lo decide el personal |
| S-14 | Eliminar un miembro elimina su cuenta (cascade + orphanRemoval) | Miembro y cuenta están unidos 1 a 1 |
| S-15 | Una solicitud que no obtiene el bloqueo de la sala a tiempo responde 409 RN-01 | Desde fuera equivale a que la sala ya se está reservando |
| S-16 | Los datos de prueba están en `import.sql` (lo que pide el enunciado), no en `migration.sql` | Hibernate solo ejecuta `import.sql` con `ddl-auto=create` |
