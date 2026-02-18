# Documentación API - EventProject Backend

## 📋 Tabla de Contenidos

1. [Información General](#información-general)
2. [Configuración Base](#configuración-base)
3. [Autenticación JWT](#autenticación-jwt)
4. [Modelos de Datos](#modelos-de-datos)
5. [Endpoints de Autenticación](#endpoints-de-autenticación)
6. [Endpoints de Usuarios](#endpoints-de-usuarios)
7. [Endpoints de Eventos](#endpoints-de-eventos)
8. [Códigos de Estado HTTP](#códigos-de-estado-http)
9. [Ejemplos Flutter/Dart](#ejemplos-flutterdart)
10. [Manejo de Errores](#manejo-de-errores)

---

## 🔧 Información General

### Base URL
```
http://localhost:8080
```

### Formato de Datos
- **Content-Type**: `application/json`
- **Accept**: `application/json`

### Autenticación
La mayoría de los endpoints requieren autenticación mediante JWT (JSON Web Token). El token debe enviarse en el header `Authorization` con el formato:
```
Authorization: Bearer <token>
```

---

## ⚙️ Configuración Base

### Puerto del Servidor
```
8080
```

### Base de Datos
- **Tipo**: MySQL
- **Puerto**: 3306
- **Base de datos**: EventProject

### JWT
- **Tiempo de expiración**: 86400000 ms (24 horas)
- **Algoritmo**: HS256

---

## 🔐 Autenticación JWT

### Flujo de Autenticación

1. **Registro/Login**: El usuario se registra o hace login
2. **Obtener Token**: El servidor devuelve un JWT token
3. **Usar Token**: Incluir el token en todas las peticiones protegidas
4. **Refresh Token**: Renovar el token cuando expire

### Endpoints Públicos (No requieren autenticación)
- `POST /createUser` - Crear usuario
- `POST /login` - Login con username/password
- `POST /api/auth/google` - Login con Google OAuth2
- `POST /api/auth/refresh` - Renovar token

### Endpoints Protegidos (Requieren autenticación)
Todos los demás endpoints requieren el header `Authorization: Bearer <token>`

---

## 📊 Modelos de Datos

### UserEntity (Usuario)

```json
{
  "id": 1,
  "username": "usuario123",
  "email": "usuario@example.com",
  "password": "hashed_password",  // Solo en creación/actualización
  "googleSub": "google_sub_id",   // Null si no usa Google
  "role": "USER",                  // "USER" o "ADMIN"
  "createdEvents": [],             // Array de eventos creados
  "sport": []                      // Array de deportes favoritos
}
```

### EventEntity (Evento)

```json
{
  "id": 1,
  "title": "Partido de Fútbol",
  "description": "Partido amistoso en el parque",
  "location": "Parque Central",
  "deporte": {
    "id": 1,
    "name": "FUTBOL"
  },
  "creator": {
    "id": 1,
    "username": "usuario123",
    "email": "usuario@example.com"
  }
}
```

### UserDTO (Para crear/actualizar usuario)

```json
{
  "username": "usuario123",
  "email": "usuario@example.com",
  "password": "password123",
  "role": "USER"
}
```

### EventDTO (Para crear/actualizar evento)

```json
{
  "title": "Partido de Fútbol",
  "description": "Partido amistoso",
  "location": "Parque Central",
  "deporte": "FUTBOL"
}
```

### Enums

#### ERole (Roles de Usuario)
- `USER`
- `ADMIN`

#### ESport (Deportes Disponibles)
- `FUTBOL`
- `BALONCESTO`
- `FUTBOL_SALA`
- `PADEL`
- `TENIS`
- `GIMNASIO`

### Validaciones

#### UserEntity
- `username`: Máximo 50 caracteres, obligatorio
- `email`: Formato email válido, máximo 80 caracteres, obligatorio
- `password`: Obligatorio
- `role`: Debe ser "USER" o "ADMIN"

#### EventEntity
- `title`: Máximo 20 caracteres, obligatorio
- `description`: Máximo 50 caracteres, obligatorio
- `location`: Máximo 50 caracteres, obligatorio
- `deporte`: Debe ser uno de los valores de ESport

---

## 🔑 Endpoints de Autenticación

### 1. POST /login
Login con username y password.

**Request:**
```json
{
  "username": "usuario123",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "mensage": "correcta autenticacion",
  "user": "usuario123"
}
```

**Errores:**
- `403 Forbidden`: Credenciales inválidas o usuario no encontrado

---

### 2. POST /api/auth/google
Login con Google OAuth2 (ID Token).

**Request:**
```json
{
  "idToken": "google_id_token_here"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": 1,
    "username": "usuario123",
    "email": "usuario@gmail.com"
  }
}
```

**Errores:**
- `400 Bad Request`: idToken es obligatorio
- `401 Unauthorized`: Token de Google inválido o expirado

---

### 3. POST /api/auth/refresh
Renovar token JWT.

**Request:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": 1,
    "username": "usuario123",
    "email": "usuario@example.com"
  }
}
```

**Errores:**
- `400 Bad Request`: Token es obligatorio
- `401 Unauthorized`: Token inválido o expirado
- `404 Not Found`: Usuario no encontrado

---

## 👤 Endpoints de Usuarios

### 1. POST /createUser
Crear un nuevo usuario (público, no requiere autenticación).

**Request:**
```json
{
  "username": "nuevo_usuario",
  "email": "nuevo@example.com",
  "password": "password123",
  "role": "USER"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "username": "nuevo_usuario",
  "email": "nuevo@example.com",
  "role": "USER",
  "googleSub": null,
  "createdEvents": [],
  "sport": []
}
```

**Errores:**
- `400 Bad Request`: Datos inválidos o campos faltantes

---

### 2. GET /findAllUsers
Obtener todos los usuarios (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "username": "usuario1",
    "email": "usuario1@example.com",
    "role": "USER"
  },
  {
    "id": 2,
    "username": "usuario2",
    "email": "usuario2@example.com",
    "role": "USER"
  }
]
```

**Errores:**
- `403 Forbidden`: Token inválido o ausente

---

### 3. GET /findUser/{username}
Buscar usuario por username (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Path Parameters:**
- `username`: Nombre de usuario a buscar (búsqueda parcial, case-insensitive)

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "username": "usuario123",
    "email": "usuario@example.com",
    "role": "USER"
  }
]
```

**Nota:** Si `username` está vacío o es null, devuelve todos los usuarios.

---

### 4. PUT /updateUser/{id}
Actualizar usuario (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Path Parameters:**
- `id`: ID del usuario a actualizar

**Request:**
```json
{
  "username": "usuario_actualizado",
  "email": "nuevo_email@example.com",
  "password": "nueva_password",
  "role": "USER"
}
```

**Response (200 OK):**
```json
{
  "user": {
    "id": 1,
    "username": "usuario_actualizado",
    "email": "nuevo_email@example.com",
    "role": "USER"
  },
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Nota:** Este endpoint devuelve un nuevo token JWT después de actualizar.

**Errores:**
- `400 Bad Request`: Datos inválidos
- `403 Forbidden`: Token inválido o ausente

---

### 5. DELETE /deleteUser
Eliminar usuario por ID (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Query Parameters:**
- `id`: ID del usuario a eliminar

**Response (200 OK):**
```
"User has been deleted"
```

**Errores:**
- `403 Forbidden`: Token inválido o ausente

---

### 6. DELETE /deleteOwnUser
Eliminar la propia cuenta del usuario autenticado (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Response (200 OK):**
```
"User has been deleted"
```

**Errores:**
- `403 Forbidden`: Token inválido o ausente

---

## 🎯 Endpoints de Eventos

### 1. POST /createEvent
Crear un nuevo evento (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Request:**
```json
{
  "title": "Partido de Fútbol",
  "description": "Partido amistoso en el parque",
  "location": "Parque Central",
  "deporte": "FUTBOL"
}
```

**Validaciones:**
- `title`: Máximo 20 caracteres, obligatorio
- `description`: Máximo 50 caracteres, obligatorio
- `location`: Máximo 50 caracteres, obligatorio
- `deporte`: Debe ser uno de: FUTBOL, BALONCESTO, FUTBOL_SALA, PADEL, TENIS, GIMNASIO

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Partido de Fútbol",
  "description": "Partido amistoso en el parque",
  "location": "Parque Central",
  "deporte": {
    "id": 1,
    "name": "FUTBOL"
  },
  "creator": {
    "id": 1,
    "username": "usuario123",
    "email": "usuario@example.com"
  }
}
```

**Errores:**
- `400 Bad Request`: Datos inválidos o validaciones fallidas
- `403 Forbidden`: Token inválido o ausente

---

### 2. GET /findAllEvents
Obtener todos los eventos (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Partido de Fútbol",
    "description": "Partido amistoso",
    "location": "Parque Central",
    "deporte": {
      "id": 1,
      "name": "FUTBOL"
    },
    "creator": {
      "id": 1,
      "username": "usuario123"
    }
  }
]
```

**Errores:**
- `403 Forbidden`: Token inválido o ausente

---

### 3. GET /findEvent/{title}
Buscar eventos por título (requiere autenticación).

**Headers:**
```
Authorization: Bearer <token>
```

**Path Parameters:**
- `title`: Título a buscar (búsqueda parcial, case-insensitive)

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Partido de Fútbol",
    "description": "Partido amistoso",
    "location": "Parque Central",
    "deporte": {
      "id": 1,
      "name": "FUTBOL"
    },
    "creator": {
      "id": 1,
      "username": "usuario123"
    }
  }
]
```

**Nota:** Si `title` está vacío o es null, devuelve todos los eventos.

**Errores:**
- `403 Forbidden`: Token inválido o ausente

---

### 4. PUT /updateEvent/{id}
Actualizar evento (requiere autenticación, solo el creador puede actualizar).

**Headers:**
```
Authorization: Bearer <token>
```

**Path Parameters:**
- `id`: ID del evento a actualizar

**Request:**
```json
{
  "title": "Partido Actualizado",
  "description": "Nueva descripción",
  "location": "Nueva ubicación",
  "deporte": "BALONCESTO"
}
```

**Validaciones:**
- Solo el creador del evento puede actualizarlo
- `title`: Máximo 20 caracteres
- `description`: Máximo 50 caracteres
- `location`: Máximo 50 caracteres
- `deporte`: Opcional, si se proporciona debe ser válido

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Partido Actualizado",
  "description": "Nueva descripción",
  "location": "Nueva ubicación",
  "deporte": {
    "id": 2,
    "name": "BALONCESTO"
  },
  "creator": {
    "id": 1,
    "username": "usuario123"
  }
}
```

**Errores:**
- `400 Bad Request`: Datos inválidos o validaciones fallidas
- `403 Forbidden`: Token inválido, ausente, o no eres el creador del evento
- `404 Not Found`: Evento no encontrado

---

### 5. DELETE /deleteEvent
Eliminar evento (requiere autenticación, solo el creador puede eliminar).

**Headers:**
```
Authorization: Bearer <token>
```

**Query Parameters:**
- `id`: ID del evento a eliminar

**Response (200 OK):**
```
"Event has been deleted"
```

**Errores:**
- `403 Forbidden`: Token inválido, ausente, o no eres el creador del evento
- `404 Not Found`: Evento no encontrado

---

## 📝 Códigos de Estado HTTP

| Código | Descripción | Cuándo se usa |
|--------|-------------|---------------|
| `200 OK` | Petición exitosa | Operaciones GET, PUT, DELETE exitosas |
| `201 Created` | Recurso creado | (No se usa actualmente, se usa 200) |
| `400 Bad Request` | Solicitud inválida | Datos de entrada inválidos, validaciones fallidas |
| `401 Unauthorized` | No autorizado | Token inválido o expirado |
| `403 Forbidden` | Prohibido | Token ausente, no autenticado, o sin permisos |
| `404 Not Found` | No encontrado | Recurso no existe |
| `500 Internal Server Error` | Error del servidor | Errores internos del servidor |

---

## 🎨 Ejemplos Flutter/Dart

### Configuración Base

```dart
// lib/config/api_config.dart
class ApiConfig {
  static const String baseUrl = 'http://localhost:8080';
  static const Duration timeout = Duration(seconds: 30);
}
```

### Modelo de Usuario

```dart
// lib/models/user.dart
class User {
  final int id;
  final String username;
  final String email;
  final String? role;
  final String? googleSub;

  User({
    required this.id,
    required this.username,
    required this.email,
    this.role,
    this.googleSub,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'],
      username: json['username'],
      email: json['email'],
      role: json['role'],
      googleSub: json['googleSub'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'username': username,
      'email': email,
      'role': role,
      'googleSub': googleSub,
    };
  }
}
```

### Modelo de Evento

```dart
// lib/models/event.dart
class Event {
  final int id;
  final String title;
  final String description;
  final String location;
  final String deporte;
  final User creator;

  Event({
    required this.id,
    required this.title,
    required this.description,
    required this.location,
    required this.deporte,
    required this.creator,
  });

  factory Event.fromJson(Map<String, dynamic> json) {
    return Event(
      id: json['id'],
      title: json['title'],
      description: json['description'],
      location: json['location'],
      deporte: json['deporte'] is Map 
          ? json['deporte']['name'] 
          : json['deporte'],
      creator: User.fromJson(json['creator']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'title': title,
      'description': description,
      'location': location,
      'deporte': deporte,
    };
  }
}
```

### Servicio de Autenticación

```dart
// lib/services/auth_service.dart
import 'package:http/http.dart' as http;
import 'dart:convert';
import '../config/api_config.dart';
import '../models/user.dart';

class AuthService {
  // Login con username/password
  Future<Map<String, dynamic>> login(String username, String password) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/login'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({
        'username': username,
        'password': password,
      }),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      return {
        'token': data['token'],
        'user': data['user'],
      };
    } else {
      throw Exception('Error en login: ${response.statusCode}');
    }
  }

  // Login con Google
  Future<Map<String, dynamic>> loginWithGoogle(String idToken) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/api/auth/google'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'idToken': idToken}),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      final error = jsonDecode(response.body);
      throw Exception(error['error'] ?? 'Error en login con Google');
    }
  }

  // Refresh token
  Future<Map<String, dynamic>> refreshToken(String token) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/api/auth/refresh'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'token': token}),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      final error = jsonDecode(response.body);
      throw Exception(error['error'] ?? 'Error al renovar token');
    }
  }

  // Crear usuario
  Future<User> createUser({
    required String username,
    required String email,
    required String password,
    String role = 'USER',
  }) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/createUser'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({
        'username': username,
        'email': email,
        'password': password,
        'role': role,
      }),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return User.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Error al crear usuario: ${response.statusCode}');
    }
  }
}
```

### Servicio de Eventos

```dart
// lib/services/event_service.dart
import 'package:http/http.dart' as http;
import 'dart:convert';
import '../config/api_config.dart';
import '../models/event.dart';

class EventService {
  final String? token;

  EventService({this.token});

  Map<String, String> get _headers => {
    'Content-Type': 'application/json',
    if (token != null) 'Authorization': 'Bearer $token',
  };

  // Crear evento
  Future<Event> createEvent({
    required String title,
    required String description,
    required String location,
    required String deporte,
  }) async {
    final response = await http.post(
      Uri.parse('${ApiConfig.baseUrl}/createEvent'),
      headers: _headers,
      body: jsonEncode({
        'title': title,
        'description': description,
        'location': location,
        'deporte': deporte,
      }),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return Event.fromJson(jsonDecode(response.body));
    } else {
      final error = response.body;
      throw Exception(error);
    }
  }

  // Obtener todos los eventos
  Future<List<Event>> getAllEvents() async {
    final response = await http.get(
      Uri.parse('${ApiConfig.baseUrl}/findAllEvents'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => Event.fromJson(json)).toList();
    } else {
      throw Exception('Error al obtener eventos: ${response.statusCode}');
    }
  }

  // Buscar eventos por título
  Future<List<Event>> searchEvents(String title) async {
    final response = await http.get(
      Uri.parse('${ApiConfig.baseUrl}/findEvent/$title'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => Event.fromJson(json)).toList();
    } else {
      throw Exception('Error al buscar eventos: ${response.statusCode}');
    }
  }

  // Actualizar evento
  Future<Event> updateEvent({
    required int eventId,
    String? title,
    String? description,
    String? location,
    String? deporte,
  }) async {
    final body = <String, dynamic>{};
    if (title != null) body['title'] = title;
    if (description != null) body['description'] = description;
    if (location != null) body['location'] = location;
    if (deporte != null) body['deporte'] = deporte;

    final response = await http.put(
      Uri.parse('${ApiConfig.baseUrl}/updateEvent/$eventId'),
      headers: _headers,
      body: jsonEncode(body),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return Event.fromJson(jsonDecode(response.body));
    } else {
      final error = response.body;
      throw Exception(error);
    }
  }

  // Eliminar evento
  Future<void> deleteEvent(int eventId) async {
    final response = await http.delete(
      Uri.parse('${ApiConfig.baseUrl}/deleteEvent?id=$eventId'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode != 200) {
      final error = response.body;
      throw Exception(error);
    }
  }
}
```

### Servicio de Usuarios

```dart
// lib/services/user_service.dart
import 'package:http/http.dart' as http;
import 'dart:convert';
import '../config/api_config.dart';
import '../models/user.dart';

class UserService {
  final String? token;

  UserService({this.token});

  Map<String, String> get _headers => {
    'Content-Type': 'application/json',
    if (token != null) 'Authorization': 'Bearer $token',
  };

  // Obtener todos los usuarios
  Future<List<User>> getAllUsers() async {
    final response = await http.get(
      Uri.parse('${ApiConfig.baseUrl}/findAllUsers'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => User.fromJson(json)).toList();
    } else {
      throw Exception('Error al obtener usuarios: ${response.statusCode}');
    }
  }

  // Buscar usuario por username
  Future<List<User>> searchUsers(String username) async {
    final response = await http.get(
      Uri.parse('${ApiConfig.baseUrl}/findUser/$username'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((json) => User.fromJson(json)).toList();
    } else {
      throw Exception('Error al buscar usuarios: ${response.statusCode}');
    }
  }

  // Actualizar usuario
  Future<Map<String, dynamic>> updateUser({
    required int userId,
    String? username,
    String? email,
    String? password,
    String? role,
  }) async {
    final body = <String, dynamic>{};
    if (username != null) body['username'] = username;
    if (email != null) body['email'] = email;
    if (password != null) body['password'] = password;
    if (role != null) body['role'] = role;

    final response = await http.put(
      Uri.parse('${ApiConfig.baseUrl}/updateUser/$userId'),
      headers: _headers,
      body: jsonEncode(body),
    ).timeout(ApiConfig.timeout);

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      final error = response.body;
      throw Exception(error);
    }
  }

  // Eliminar usuario
  Future<void> deleteUser(int userId) async {
    final response = await http.delete(
      Uri.parse('${ApiConfig.baseUrl}/deleteUser?id=$userId'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode != 200) {
      throw Exception('Error al eliminar usuario');
    }
  }

  // Eliminar propia cuenta
  Future<void> deleteOwnUser() async {
    final response = await http.delete(
      Uri.parse('${ApiConfig.baseUrl}/deleteOwnUser'),
      headers: _headers,
    ).timeout(ApiConfig.timeout);

    if (response.statusCode != 200) {
      throw Exception('Error al eliminar cuenta');
    }
  }
}
```

### Ejemplo de Uso en Flutter

```dart
// lib/main.dart (ejemplo básico)
import 'package:flutter/material.dart';
import 'services/auth_service.dart';
import 'services/event_service.dart';
import 'services/user_service.dart';

void main() {
  runApp(MyApp());
}

class MyApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'EventProject',
      home: LoginScreen(),
    );
  }
}

class LoginScreen extends StatefulWidget {
  @override
  _LoginScreenState createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _authService = AuthService();
  final _usernameController = TextEditingController();
  final _passwordController = TextEditingController();
  String? _token;

  Future<void> _login() async {
    try {
      final result = await _authService.login(
        _usernameController.text,
        _passwordController.text,
      );
      setState(() {
        _token = result['token'];
      });
      Navigator.push(
        context,
        MaterialPageRoute(
          builder: (context) => EventsScreen(token: _token!),
        ),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error: $e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Login')),
      body: Padding(
        padding: EdgeInsets.all(16.0),
        child: Column(
          children: [
            TextField(
              controller: _usernameController,
              decoration: InputDecoration(labelText: 'Username'),
            ),
            TextField(
              controller: _passwordController,
              decoration: InputLabel(labelText: 'Password'),
              obscureText: true,
            ),
            ElevatedButton(
              onPressed: _login,
              child: Text('Login'),
            ),
          ],
        ),
      ),
    );
  }
}

class EventsScreen extends StatefulWidget {
  final String token;

  EventsScreen({required this.token});

  @override
  _EventsScreenState createState() => _EventsScreenState();
}

class _EventsScreenState extends State<EventsScreen> {
  final _eventService = EventService(token: null);
  List<Event> _events = [];

  @override
  void initState() {
    super.initState();
    _eventService.token = widget.token;
    _loadEvents();
  }

  Future<void> _loadEvents() async {
    try {
      final events = await _eventService.getAllEvents();
      setState(() {
        _events = events;
      });
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error: $e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Eventos')),
      body: ListView.builder(
        itemCount: _events.length,
        itemBuilder: (context, index) {
          final event = _events[index];
          return ListTile(
            title: Text(event.title),
            subtitle: Text(event.description),
            trailing: Text(event.deporte),
          );
        },
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () {
          // Navegar a pantalla de crear evento
        },
        child: Icon(Icons.add),
      ),
    );
  }
}
```

---

## ⚠️ Manejo de Errores

### Errores Comunes

#### 403 Forbidden
**Causa:** Token inválido, ausente o expirado
**Solución:** 
- Verificar que el token esté incluido en el header `Authorization`
- Renovar el token usando `/api/auth/refresh`
- Hacer login nuevamente

#### 400 Bad Request
**Causa:** Datos inválidos o validaciones fallidas
**Ejemplos:**
- Título de evento mayor a 20 caracteres
- Descripción mayor a 50 caracteres
- Deporte inválido
- Email inválido

**Solución:** Verificar los datos enviados cumplen con las validaciones

#### 404 Not Found
**Causa:** Recurso no encontrado
**Solución:** Verificar que el ID del recurso existe

### Manejo de Errores en Flutter

```dart
try {
  final event = await eventService.createEvent(
    title: 'Mi Evento',
    description: 'Descripción',
    location: 'Ubicación',
    deporte: 'FUTBOL',
  );
  // Éxito
} on http.ClientException catch (e) {
  // Error de conexión
  print('Error de conexión: $e');
} catch (e) {
  // Otros errores
  final errorMessage = e.toString();
  if (errorMessage.contains('403')) {
    // Token inválido, renovar o hacer login
  } else if (errorMessage.contains('400')) {
    // Datos inválidos
  } else if (errorMessage.contains('404')) {
    // Recurso no encontrado
  }
}
```

---

## 📦 Dependencias Flutter Recomendadas

Agrega estas dependencias a tu `pubspec.yaml`:

```yaml
dependencies:
  flutter:
    sdk: flutter
  http: ^1.1.0
  shared_preferences: ^2.2.2  # Para guardar el token
  google_sign_in: ^6.1.5        # Para login con Google (opcional)
```

---

## 🔒 Seguridad

### Almacenamiento del Token

**Recomendación:** Usar `shared_preferences` o `flutter_secure_storage` para guardar el token de forma segura.

```dart
import 'package:shared_preferences/shared_preferences.dart';

class TokenStorage {
  static const String _tokenKey = 'jwt_token';

  static Future<void> saveToken(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_tokenKey, token);
  }

  static Future<String?> getToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_tokenKey);
  }

  static Future<void> deleteToken() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_tokenKey);
  }
}
```

### Interceptor HTTP (Opcional)

Para agregar automáticamente el token a todas las peticiones:

```dart
class ApiClient {
  final http.Client _client = http.Client();
  String? _token;

  void setToken(String token) {
    _token = token;
  }

  Future<http.Response> get(String url) async {
    return _client.get(
      Uri.parse(url),
      headers: {
        'Content-Type': 'application/json',
        if (_token != null) 'Authorization': 'Bearer $_token',
      },
    );
  }

  Future<http.Response> post(String url, {Map<String, dynamic>? body}) async {
    return _client.post(
      Uri.parse(url),
      headers: {
        'Content-Type': 'application/json',
        if (_token != null) 'Authorization': 'Bearer $_token',
      },
      body: body != null ? jsonEncode(body) : null,
    );
  }

  // Similar para PUT, DELETE, etc.
}
```

---

## 📱 Ejemplo Completo de Flujo

### 1. Registro de Usuario
```dart
final authService = AuthService();
final user = await authService.createUser(
  username: 'nuevo_usuario',
  email: 'nuevo@example.com',
  password: 'password123',
);
```

### 2. Login
```dart
final result = await authService.login('nuevo_usuario', 'password123');
final token = result['token'];
await TokenStorage.saveToken(token);
```

### 3. Crear Evento
```dart
final eventService = EventService(token: token);
final event = await eventService.createEvent(
  title: 'Partido de Fútbol',
  description: 'Partido amistoso',
  location: 'Parque Central',
  deporte: 'FUTBOL',
);
```

### 4. Listar Eventos
```dart
final events = await eventService.getAllEvents();
```

### 5. Actualizar Evento
```dart
final updatedEvent = await eventService.updateEvent(
  eventId: event.id,
  title: 'Partido Actualizado',
  description: 'Nueva descripción',
);
```

### 6. Eliminar Evento
```dart
await eventService.deleteEvent(event.id);
```

---

## 📝 Notas Importantes

1. **Token JWT**: El token expira después de 24 horas. Implementa renovación automática antes de que expire.

2. **Validaciones**: Siempre valida los datos en el frontend antes de enviarlos al backend.

3. **Manejo de Errores**: Implementa manejo de errores robusto para mejorar la experiencia del usuario.

4. **Conexión**: Para desarrollo local, usa `http://localhost:8080`. Para producción, cambia a la URL del servidor.

5. **Seguridad**: Nunca hardcodees tokens o credenciales en el código. Usa variables de entorno o archivos de configuración.

6. **Refresh Token**: Implementa lógica para renovar el token automáticamente cuando expire o antes de que expire.

---

## 🚀 Próximos Pasos

1. Configurar la URL base según el entorno (desarrollo/producción)
2. Implementar almacenamiento seguro del token
3. Crear modelos de datos completos
4. Implementar servicios de API
5. Crear pantallas de UI
6. Implementar manejo de errores
7. Agregar validaciones en el frontend
8. Implementar renovación automática de tokens

---

**Última actualización:** 2026-02-18
**Versión API:** 1.0
