package com.EventProject.Controller;

import com.EventProject.Entity.UserEntity;
import com.EventProject.Security.Jwt.JwtUtils;
import com.EventProject.Service.GoogleIdTokenService;
import com.EventProject.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador de autenticación: login con Google (OAuth2).
 * Pensado para que el frontend iOS envíe el ID Token de Google y reciba un JWT propio para las siguientes peticiones.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final GoogleIdTokenService googleIdTokenService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    public AuthController(GoogleIdTokenService googleIdTokenService, JwtUtils jwtUtils, UserRepository userRepository) {
        this.googleIdTokenService = googleIdTokenService;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    /**
     * Login con Google.
     * El cliente (iOS) envía el ID Token obtenido con Google Sign-In; el backend lo verifica,
     * obtiene o crea el usuario y devuelve un JWT propio para usar en Authorization: Bearer &lt;token&gt;.
     *
     * Body: { "idToken": "&lt;id_token_de_google&gt;" }
     * Respuesta: { "token": "&lt;jwt&gt;", "user": { "id", "username", "email" } }
     */
    @PostMapping(value = "/google", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String idToken = body != null ? body.get("idToken") : null;
        if (idToken == null || idToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "idToken es obligatorio"));
        }

        Optional<UserEntity> userOpt = googleIdTokenService.verifyAndGetOrCreateUser(idToken);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Token de Google inválido o expirado"));
        }

        UserEntity user = userOpt.get();
        String jwt = jwtUtils.generateToken(user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", jwt);
        response.put("user", buildUserMap(user));

        return ResponseEntity.ok(response);
    }

    /**
     * Refresh token endpoint.
     * Valida el token actual y genera uno nuevo para el usuario.
     * 
     * Body: { "token": "<jwt_token_actual>" }
     * Respuesta: { "token": "<nuevo_jwt>", "user": { "id", "username", "email" } }
     */
    @PostMapping(value = "/refresh", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> body) {
        String token = body != null ? body.get("token") : null;
        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Token es obligatorio"));
        }

        // Validar el token
        if (!jwtUtils.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token inválido o expirado"));
        }

        // Obtener el username del token
        String username;
        try {
            username = jwtUtils.getUsernameFromToken(token);
            if (username == null || username.isBlank()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Token no contiene un username válido"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Error al procesar el token: " + e.getMessage()));
        }
        
        // Buscar el usuario
        Optional<UserEntity> userOpt = userRepository.findFirstByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
        }

        UserEntity user = userOpt.get();
        
        // Generar nuevo token
        String newToken = jwtUtils.generateToken(user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", newToken);
        response.put("user", buildUserMap(user));

        return ResponseEntity.ok(response);
    }

    private Map<String, Object> buildUserMap(UserEntity user) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", user.getId());
        m.put("username", user.getUsername());
        m.put("email", user.getEmail());
        m.put("firstName", user.getFirstName());
        m.put("lastName", user.getLastName());
        m.put("avatarUrl", user.getAvatarUrl());
        m.put("bio", user.getBio());
        m.put("location", user.getLocation());
        return m;
    }
}
