package com.EventProject.Controller;

import com.EventProject.Entity.*;
import com.EventProject.repository.UserRepository;
import com.EventProject.Security.Jwt.JwtUtils;
import jakarta.validation.Valid;
import org.apache.catalina.User;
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
                .build();

        userRepository.save(user);
        Map<String, Object> userResponse = new HashMap<>();
        userResponse.put("id", user.getId());
        userResponse.put("username", user.getUsername());
        userResponse.put("email", user.getEmail());
        userResponse.put("role", user.getRole() != null ? user.getRole().name() : null);
        return ResponseEntity.ok(userResponse);
    }

    /** Busca usuarios por nombre; si username está vacío, devuelve todos. Respuesta: lista de mapas (id, username, email, role). */
    @GetMapping("/findUser/{username}")
    public ResponseEntity<?> findUserByUsername(@PathVariable String username) {
        List<UserEntity> list;
        if (username == null || username.isBlank()) {
            list = (List<UserEntity>) userRepository.findAll();
        } else {
            list = userRepository.findByUsernameContainingIgnoreCase(username);
        }
        List<Map<String, Object>> result = list.stream()
                .map(u -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", u.getId());
                    m.put("username", u.getUsername());
                    m.put("email", u.getEmail());
                    m.put("role", u.getRole() != null ? u.getRole().name() : null);
                    return m;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Obtiene todos los usuarios.
     */
    @GetMapping("/findAllUsers")
    public ResponseEntity<?> findAllUsers() {
        List<UserEntity> users = (List<UserEntity>) userRepository.findAll();
        List<Map<String, Object>> result = users.stream()
                .map(u -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", u.getId());
                    m.put("username", u.getUsername());
                    m.put("email", u.getEmail());
                    m.put("role", u.getRole() != null ? u.getRole().name() : null);
                    return m;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** Actualiza un usuario por id; devuelve el usuario actualizado y un nuevo JWT. */
    @PutMapping("/updateUser/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @Valid @RequestBody UserDTO userDTO) {
        UserEntity userUpdated = UserEntity.builder()
                .id(Long.valueOf(id))
                .username(userDTO.getUsername())
                .email(userDTO.getEmail())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .role(ERole.valueOf(userDTO.getRole()))
                .build();

        UserEntity savedUser = userRepository.save(userUpdated);

        String newToken = jwtUtils.generateToken(savedUser.getUsername());

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", savedUser.getId());
        userMap.put("username", savedUser.getUsername());
        userMap.put("email", savedUser.getEmail());
        userMap.put("role", savedUser.getRole() != null ? savedUser.getRole().name() : null);

        Map<String, Object> response = new HashMap<>();
        response.put("user", userMap);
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
}
