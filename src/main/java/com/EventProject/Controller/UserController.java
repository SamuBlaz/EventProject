package com.EventProject.Controller;

import com.EventProject.Entity.*;
import com.EventProject.repository.UserRepository;
import com.EventProject.Security.Jwt.JwtUtils;
import com.EventProject.Service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador REST de usuarios: registro (crear usuario) y borrado.
 */
@RestController
public class UserController {

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private EmailService emailService;

    /**
     * Crea un nuevo usuario a partir del DTO.
     * Convierte los deportes (strings) a EventEntity con ESport y cifra la contraseña antes de guardar.
     */
    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserDTO userDTO) {

        UserEntity user = UserEntity.builder()
                .username(userDTO.getUsername())
                .email(userDTO.getEmail())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .role(ERole.valueOf(userDTO.getRole()))
                .firstName(userDTO.getFirstName())
                .lastName(userDTO.getLastName())
                .avatarUrl(userDTO.getAvatarUrl())
                .bio(userDTO.getBio())
                .location(userDTO.getLocation())
                .build();

        userRepository.save(user);
        emailService.sendWelcomeEmail(user);
        return ResponseEntity.ok(toUserMap(user));
    }

    /** Busca usuarios por nombre; si username está vacío, devuelve todos. Respuesta: lista de mapas con perfil básico. */
    @GetMapping("/findUser/{username}")
    public ResponseEntity<?> findUserByUsername(@PathVariable String username) {
        List<UserEntity> list;
        if (username == null || username.isBlank()) {
            list = (List<UserEntity>) userRepository.findAll();
        } else {
            list = userRepository.findByUsernameContainingIgnoreCase(username);
        }
        List<Map<String, Object>> result = list.stream().map(this::toUserMap).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Obtiene todos los usuarios (incluye perfil básico).
     */
    @GetMapping("/findAllUsers")
    public ResponseEntity<?> findAllUsers() {
        List<UserEntity> users = (List<UserEntity>) userRepository.findAll();
        List<Map<String, Object>> result = users.stream().map(this::toUserMap).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** Actualiza un usuario por id; devuelve el usuario actualizado y un nuevo JWT. Campos de perfil opcionales: si no se envían se mantienen. */
    @PutMapping("/updateUser/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @Valid @RequestBody UserDTO userDTO) {
        UserEntity existing = userRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        existing.setUsername(userDTO.getUsername());
        existing.setEmail(userDTO.getEmail());
        if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        existing.setRole(ERole.valueOf(userDTO.getRole()));
        if (userDTO.getFirstName() != null) existing.setFirstName(userDTO.getFirstName());
        if (userDTO.getLastName() != null) existing.setLastName(userDTO.getLastName());
        if (userDTO.getAvatarUrl() != null) existing.setAvatarUrl(userDTO.getAvatarUrl());
        if (userDTO.getBio() != null) existing.setBio(userDTO.getBio());
        if (userDTO.getLocation() != null) existing.setLocation(userDTO.getLocation());

        UserEntity savedUser = userRepository.save(existing);
        String newToken = jwtUtils.generateToken(savedUser.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("user", toUserMap(savedUser));
        response.put("token", newToken);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un usuario por su ID (pasado como parámetro de consulta "id").
     */
    @DeleteMapping("/deleteUser")
    public String deleteUser(@RequestParam String id) {
        userRepository.deleteById(Long.parseLong(id));
        return "User has been deleted";
    }
    /**
     * Elimina la propia cuenta del usuario.
     */
    @DeleteMapping("/deleteOwnUser")
    public String deleteOwnUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        UserEntity creator = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.deleteById(creator.getId());
        return "User has been deleted";
    }

    /** Construye el mapa de usuario para respuestas (id, username, email, role, perfil básico). */
    private Map<String, Object> toUserMap(UserEntity u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("email", u.getEmail());
        m.put("role", u.getRole() != null ? u.getRole().name() : null);
        m.put("firstName", u.getFirstName());
        m.put("lastName", u.getLastName());
        m.put("avatarUrl", u.getAvatarUrl());
        m.put("bio", u.getBio());
        m.put("location", u.getLocation());
        return m;
    }
}
