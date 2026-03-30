# EventProject Backend

Backend REST en Spring Boot para gestionar eventos deportivos: registro/login, creación de eventos, participación de usuarios y recuperación de contraseña por email.

## Stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA (Hibernate)
- MySQL
- Maven

## Funcionalidades

- Autenticación:
  - Login clásico con `POST /login`
  - Login con Google ID Token (`POST /api/auth/google`)
  - Refresh de JWT (`POST /api/auth/refresh`)
- Usuarios:
  - Alta de usuario (`POST /createUser`)
  - Consulta y actualización de perfil
  - Borrado de cuenta propia
- Eventos:
  - Crear, listar, buscar, actualizar y eliminar eventos
  - Unirse/salir de eventos
  - Limpieza automática de eventos pasados (scheduler)
- Recuperación de contraseña:
  - Solicitud de reset por email (`POST /api/password/forgot`)
  - Reset con token (`POST /api/password/reset`)

## Arranque rápido (local)

### 1) Requisitos

- Java 17+
- MySQL en ejecución

### 2) Configurar propiedades

Archivo: `src/main/resources/application.properties`

Configura al menos:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `jwt.secret.key`
- `google.client-id`
- `spring.mail.host`
- `spring.mail.port`
- `spring.mail.username`
- `spring.mail.password`

### 3) Ejecutar

```bash
./mvnw spring-boot:run
```

API disponible en:

```text
http://localhost:8080
```

## Endpoints principales

### Públicos

- `POST /createUser`
- `POST /login`
- `POST /api/auth/google`
- `POST /api/auth/refresh`
- `POST /api/password/forgot`
- `POST /api/password/reset`
- `GET /reset-password.html` (formulario web de reset servido por backend)

### Protegidos (JWT Bearer)

- Usuarios: `/findAllUsers`, `/findUser/{username}`, `/updateUser/{id}`, `/deleteOwnUser`, etc.
- Eventos: `/createEvent`, `/findAllEvents`, `/updateEvent/{id}`, `/event/join/{eventId}`, `/event/leave/{eventId}`, etc.

## Estructura del proyecto

| Paquete / clase | Descripción |
|-----------------|-------------|
| `EventProjectApplication` | Punto de entrada y configuración base (scheduling/async). |
| `Controller` | API REST (`AuthController`, `UserController`, `EventController`, `PasswordResetController`). |
| `Entity` | Entidades JPA, DTOs y enums de dominio. |
| `repository` | Acceso a datos con Spring Data (consultas y joins). |
| `Service` | Lógica de negocio (Google login, email, scheduler, user details). |
| `Security` | JWT, filtros y configuración de rutas/autenticación. |

## Documentación de API

- JSON por endpoint para frontend: `docs/API_JSON_FRONTEND.md`

## Notas para producción

- No subir secretos ni credenciales al repositorio.
- Mover secrets a variables de entorno / gestor de secretos.
- Usar HTTPS.
- Valorar migraciones de BD (Flyway/Liquibase) en lugar de depender de `ddl-auto`.

