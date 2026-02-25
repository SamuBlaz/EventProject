# API EventProject – JSON por endpoint (referencia para frontend)

Base URL: `http://localhost:8080`  
Autenticación: en endpoints protegidos enviar header `Authorization: Bearer <token>`.

**Última verificación:** Script `test_endpoints_completo.ps1` ejecutado correctamente (19/19 pruebas).

---

## 1. Autenticación (sin token)

### POST `/api/auth/google`
Login con Google. Body: ID Token de Google Sign-In.

**Request:**
```json
{
  "idToken": "<id_token_obtenido_de_Google_Sign-In>"
}
```

**Response 200:**
```json
{
  "token": "<jwt>",
  "user": {
    "id": 1,
    "username": "nombre_usuario",
    "email": "usuario@ejemplo.com"
  }
}
```

**Errores:** `400` (idToken faltante), `401` (token Google inválido/expirado).

---

### POST `/api/auth/refresh`
Renovar JWT. Body: token actual.

**Request:**
```json
{
  "token": "<jwt_actual>"
}
```

**Response 200:**
```json
{
  "token": "<nuevo_jwt>",
  "user": {
    "id": 1,
    "username": "nombre_usuario",
    "email": "usuario@ejemplo.com"
  }
}
```

**Errores:** `400` (token faltante), `401` (token inválido/expirado o usuario no encontrado).

---

### POST `/login`
Login con username y contraseña (no Google).

**Request:**
```json
{
  "username": "mi_usuario",
  "password": "mi_contraseña"
}
```

**Response 200:**
```json
{
  "token": "<jwt>",
  "mensage": "correcta autenticacion",
  "user": "mi_usuario"
}
```
(Header `Authorization: Bearer <token>` también se envía en la respuesta.)

**Errores:** `401` (credenciales incorrectas).

---

## 2. Usuarios

### POST `/createUser` (público)
Crear usuario. No requiere token.

**Request:**
```json
{
  "username": "nuevo_usuario",
  "email": "email@ejemplo.com",
  "password": "contraseña_segura",
  "role": "USER"
}
```
`role`: `"USER"` o `"ADMIN"`. Opcionales: `createdEvents`, `participatingEvents`, `deportes` (sets de strings).

**Response 200:** Objeto usuario (entidad completa, incluye `password` cifrado).
```json
{
  "id": 1,
  "username": "nuevo_usuario",
  "email": "email@ejemplo.com",
  "password": "$2a$10$...",
  "googleSub": null,
  "joinedEvents": [],
  "role": "USER",
  "sport": null
}
```

---

### GET `/findUser/{username}` (protegido)
Buscar usuarios por username (contiene el texto). Si `username` está vacío, devuelve todos.

**Request:** Sin body. Path: `username` (ej. `findUser/juan`).

**Response 200:** Array de usuarios.
```json
[
  {
    "id": 1,
    "username": "juan",
    "email": "juan@ejemplo.com",
    "password": "$2a$10$...",
    "googleSub": null,
    "joinedEvents": [],
    "role": "USER",
    "sport": []
  }
]
```

---

### GET `/findAllUsers` (protegido)
Listar todos los usuarios.

**Request:** Sin body.

**Response 200:** Array de usuarios (mismo formato que en `findUser`).

---

### PUT `/updateUser/{id}` (protegido)
Actualizar usuario por ID.

**Request:**
```json
{
  "username": "nuevo_username",
  "email": "nuevo@ejemplo.com",
  "password": "nueva_contraseña",
  "role": "USER"
}
```

**Response 200:**
```json
{
  "user": {
    "id": 1,
    "username": "nuevo_username",
    "email": "nuevo@ejemplo.com",
    "password": "$2a$10$...",
    "googleSub": null,
    "joinedEvents": [],
    "role": "USER",
    "sport": null
  },
  "token": "<nuevo_jwt>"
}
```

---

### DELETE `/deleteUser` (protegido)
Eliminar usuario por ID. Query: `?id=<id>`.

**Request:** Sin body. URL ejemplo: `DELETE /deleteUser?id=1`

**Response 200:** Texto `"User has been deleted"`.

---

### DELETE `/deleteOwnUser` (protegido)
Eliminar la cuenta del usuario autenticado.

**Request:** Sin body.

**Response 200:** Texto `"User has been deleted"`.

---

## 3. Eventos

### POST `/createEvent` (protegido)
Crear evento. El usuario autenticado es el creador (cuenta como unido a participants).

**Request:**
```json
{
  "title": "Partido de fútbol",
  "description": "Quedada en el parque",
  "location": "Parque Central",
  "eventDateTime": "2026-03-15T18:00:00",
  "deporte": "FUTBOL"
}
```
- `title`: máx. 20 caracteres.  
- `description`: máx. 50.  
- `location`: máx. 50.  
- `eventDateTime`: obligatorio, formato ISO-8601 (ej. `2026-03-15T18:00:00`).  
- `deporte`: uno de `FUTBOL`, `PADEL`, `BALONCESTO`, `FUTBOL_SALA`, `TENIS`, `GIMNASIO`.

**Response 200:** EventDTO con visibilidad (maxPlayers, joinedCount, participants).
```json
{
  "id": 1,
  "title": "Partido de fútbol",
  "description": "Quedada en el parque",
  "location": "Parque Central",
  "eventDateTime": "2026-03-15T18:00:00",
  "deporte": "FUTBOL",
  "creator": {
    "id": 1,
    "username": "creador",
    "email": "creador@ejemplo.com"
  },
  "maxPlayers": 22,
  "joinedCount": 1,
  "participants": []
}
```

**Errores:** `400` (validación, deporte inválido, eventDateTime faltante), `403` (no autenticado).

---

### GET `/findEvent/{title}` (protegido)
Buscar eventos por título (contiene el texto). Si `title` está vacío, devuelve todos.

**Request:** Sin body. Path: `title` (ej. `findEvent/Partido`).

**Response 200:** Array de EventDTO (mismo formato que respuesta de createEvent/updateEvent).
```json
[
  {
    "id": 1,
    "title": "Partido de fútbol",
    "description": "Quedada en el parque",
    "location": "Parque Central",
    "eventDateTime": "2026-03-15T18:00:00",
    "deporte": "FUTBOL",
    "creator": { ... },
    "maxPlayers": 22,
    "joinedCount": 2,
    "participants": [
      { "id": 2, "username": "otro_usuario" }
    ]
  }
]
```

---

### GET `/findAllEvents` (protegido)
Listar todos los eventos.

**Request:** Sin body.

**Response 200:** Array de EventDTO (mismo formato que en findEvent).

---

### GET `/events/joined` (protegido)
Eventos en los que el usuario de la sesión se ha unido como participante (no incluye eventos que solo haya creado).

**Request:** Sin body. Header `Authorization: Bearer <token>`.

**Response 200:** Array de EventDTO (mismo formato: id, title, description, location, eventDateTime, deporte, creator, maxPlayers, joinedCount, participants).

**Errores:** `403` (no autenticado).

---

### PUT `/updateEvent/{id}` (protegido)
Actualizar evento. Solo el creador puede actualizarlo.

**Request:** Mismo body que createEvent (todos los campos editables). Opcional enviar solo los que cambian; si no se envía `eventDateTime` se mantiene el actual.
```json
{
  "title": "Partido actualizado",
  "description": "Nueva descripción",
  "location": "Nuevo lugar",
  "eventDateTime": "2026-03-16T19:00:00",
  "deporte": "FUTBOL"
}
```

**Response 200:** EventDTO actualizado (con maxPlayers, joinedCount, participants).

**Errores:** `403` (no eres el creador), `404` (evento no encontrado).

---

### POST `/event/join/{eventId}` (protegido)
Unirse a un evento. El usuario autenticado se añade a participantes (no se puede unir el creador ni si ya está unido o el evento está lleno).

**Request:** Sin body. Path: `eventId` (Long). Ej. `POST /event/join/1`

**Response 200:** EventDTO actualizado (joinedCount y participants ya incluyen al nuevo usuario).
```json
{
  "id": 1,
  "title": "Partido de fútbol",
  "description": "Quedada en el parque",
  "location": "Parque Central",
  "eventDateTime": "2026-03-15T18:00:00",
  "deporte": "FUTBOL",
  "creator": { ... },
  "maxPlayers": 22,
  "joinedCount": 2,
  "participants": [
    { "id": 2, "username": "nuevo_participante" }
  ]
}
```

**Errores:** `400` (ya unido, eres el creador, evento completo), `404` (evento no encontrado), `403` (no autenticado).

---

### DELETE `/event/leave/{eventId}` (protegido)
Salir de un evento. Solo aplica a usuarios que están en `participants` (el creador no está en participants). En el front no mostrar el botón al creador ni a quien no se ha unido.

**Request:** Sin body. Path: `eventId` (Long). Ej. `DELETE /event/leave/1`

**Response 200:** EventDTO actualizado (joinedCount y participants sin el usuario que salió).

**Errores:** `400` (no estás unido, o eres el creador), `404` (evento no encontrado), `403` (no autenticado).

---

### DELETE `/deleteEvent/{id}` (protegido)
Eliminar evento. Solo el creador puede eliminarlo. Id en la ruta.

**Request:** Sin body. URL ejemplo: `DELETE /deleteEvent/1`

**Response 200:** Texto `"Event has been deleted"`.

**Errores:** `403` (no eres el creador), `404` (evento no encontrado).

---

## Resumen de tipos

| Concepto        | Uso |
|-----------------|-----|
| **ParticipantDTO** | Cada elemento de `event.participants`: `{ "id": number, "username": string }`. |
| **EventDTO**    | Respuesta de eventos: incluye `id`, `title`, `description`, `location`, `eventDateTime`, `deporte`, `creator` (CreatorDTO: id, username, email), `maxPlayers`, `joinedCount`, `participants` (array de ParticipantDTO). |
| **UserEntity**  | Usuario completo (incluye `password` en respuestas de createUser/findUser/updateUser). |
| **eventDateTime** | Siempre ISO-8601: `"YYYY-MM-DDTHH:mm:ss"` (ej. `"2026-03-15T18:00:00"`). |
| **deporte**     | String: `FUTBOL`, `PADEL`, `BALONCESTO`, `FUTBOL_SALA`, `TENIS`, `GIMNASIO`. |
| **role**        | String: `USER` o `ADMIN`. |

---

*Documento generado para el frontend. Los eventos se borran automáticamente cuando `eventDateTime` es anterior a la hora actual.*
