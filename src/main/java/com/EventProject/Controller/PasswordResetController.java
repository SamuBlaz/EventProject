package com.EventProject.Controller;

import com.EventProject.Entity.UserEntity;
import com.EventProject.Service.EmailService;
import com.EventProject.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Controlador para el flujo de "olvidé mi contraseña".
 * Expone endpoints públicos para solicitar el reseteo y establecer una nueva contraseña mediante token.
 */
@RestController
@RequestMapping("/api/password")
public class PasswordResetController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordResetController(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /**
     * Endpoint para solicitar el reseteo de contraseña.
     * Body: { "email": "<correo_del_usuario>" }
     * Respuesta siempre 200 con mensaje genérico para no filtrar si el email existe.
     */
    @PostMapping("/forgot")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body != null ? body.get("email") : null;
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email es obligatorio"));
        }

        Optional<UserEntity> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            String token = UUID.randomUUID().toString();
            LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);

            user.setPasswordResetToken(token);
            user.setPasswordResetExpiresAt(expiresAt);
            userRepository.save(user);

            emailService.sendPasswordResetEmail(user, token);
        }

        return ResponseEntity.ok(Map.of(
                "message", "Si el email existe en el sistema, se han enviado instrucciones para restablecer la contraseña."
        ));
    }

    /**
     * Endpoint para establecer una nueva contraseña a partir del token recibido por email.
     * Body: { "token": "<token_de_reseteo>", "newPassword": "<nueva_contraseña>" }
     */
    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = body != null ? body.get("token") : null;
        String newPassword = body != null ? body.get("newPassword") : null;

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Token y nueva contraseña son obligatorios"));
        }

        Optional<UserEntity> userOpt = userRepository.findByPasswordResetToken(token);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Token inválido o ya utilizado"));
        }

        UserEntity user = userOpt.get();
        LocalDateTime expiresAt = user.getPasswordResetExpiresAt();
        if (expiresAt == null || expiresAt.isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El token ha expirado. Solicita un nuevo reseteo de contraseña."));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiresAt(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "La contraseña se ha actualizado correctamente."));
    }
}

