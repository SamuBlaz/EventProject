# EventProject

Aplicación Spring Boot para gestionar eventos deportivos: creación, búsqueda, unirse/salir y borrado. Autenticación con JWT y opción de login con Google (ID Token).

## Estructura del código

##prueba para git y agente

| Paquete / clase | Descripción |
|-----------------|-------------|
| **EventProjectApplication** | Punto de entrada; habilita scheduling (limpieza de eventos pasados). |
| **Entity** | Entidades JPA: `EventEntity`, `UserEntity`, `SportEntity`. DTOs: `EventDTO`, `UserDTO`, `ParticipantDTO`, `CreatorDTO`. Enums: `ESport` (deportes y maxPlayers), `ERole` (USER, ADMIN). |
| **Controller** | REST: `EventController` (eventos, join/leave), `UserController` (usuarios CRUD), `AuthController` (login Google, refresh token). |
| **repository** | `EventRepository`, `UserRepository`, `SportRepository`. Consultas con JOIN FETCH para participantes y creador. |
| **Service** | `UserDetailsServiceImpl` (carga usuario para Spring Security), `GoogleIdTokenService` (verifica ID Token y obtiene/crea usuario), `EventCleanupScheduler` (borra eventos con fecha pasada cada minuto). |
| **Security** | `SecurityConfig` (JWT, rutas públicas, PasswordEncoder), `JwtUtils` (generar/validar token), `JwtAuthenticationFilter` (login con username/password), `JwtAuthorizationFilter` (validar Bearer en cada petición). |

## Funciones principales

- **Eventos**: crear, listar, buscar por título, actualizar (solo creador), eliminar (solo creador), unirse, salir. Eventos con `eventDateTime` se borran automáticamente cuando la fecha ha pasado.
- **Usuarios**: registro, búsqueda, actualización, borrado. Login por formulario (/login) o por Google (/api/auth/google). Respuestas de usuario sin entidad completa para evitar ciclos en JSON.
- **Participación**: tabla `user_events` (event_id, user_id). El creador no está en `participants`; cuenta como unido por defecto. Máximo de jugadores según deporte (ESport.getMaxPlayers()).

La API para el frontend está descrita en `docs/API_JSON_FRONTEND.md`.
