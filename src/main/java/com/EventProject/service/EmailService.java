package com.EventProject.service;

import com.EventProject.entity.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Servicio para envío de correos (bienvenida, verificación, etc.).
 * Los envíos se ejecutan en segundo plano (@Async) para no bloquear el registro.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@eventproject.local}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envía un correo de bienvenida al usuario recién registrado.
     * Se ejecuta de forma asíncrona; si falla el envío, se registra en log y no se relanza la excepción.
     */
    @Async
    public void sendWelcomeEmail(UserEntity user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }
        String to = user.getEmail().trim();
        String displayName = (user.getFirstName() != null && !user.getFirstName().isBlank())
                ? user.getFirstName()
                : (user.getUsername() != null ? user.getUsername() : "Usuario");

        String subject = "Bienvenido a EventProject";
        String body = "Hola, " + displayName + ",\n\n"
                + "Tu cuenta en EventProject se ha creado correctamente.\n"
                + "Tu nombre de usuario es: " + (user.getUsername() != null ? user.getUsername() : to) + ".\n\n"
                + "¡Gracias por unirte!";

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.debug("Email de bienvenida enviado a {}", to);
        } catch (Exception e) {
            log.error("Error enviando email de bienvenida a {}: {}", to, e.getMessage());
        }
    }

    /**
     * Envía un correo con el enlace/token para restablecer la contraseña.
     * No revela si el usuario existe o no; se debe llamar solo cuando ya se ha comprobado la existencia.
     */
    @Async
    public void sendPasswordResetEmail(UserEntity user, String token) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank() || token == null || token.isBlank()) {
            return;
        }
        String to = user.getEmail().trim();
        String displayName = (user.getFirstName() != null && !user.getFirstName().isBlank())
                ? user.getFirstName()
                : (user.getUsername() != null ? user.getUsername() : "Usuario");

        String subject = "Restablece tu contraseña en EventProject";

        // Página servida por este backend (src/main/resources/static)
        String resetLink = "http://localhost:8080/reset-password.html?token=" + token;

        String body = "Hola, " + displayName + ",\n\n"
                + "Hemos recibido una solicitud para restablecer la contraseña de tu cuenta en EventProject.\n"
                + "Si tú hiciste esta solicitud, puedes establecer una nueva contraseña usando este enlace:\n\n"
                + resetLink + "\n\n"
                + "Si no has solicitado el cambio, puedes ignorar este correo.\n\n"
                + "Este enlace caduca en aproximadamente 1 hora.";

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.debug("Email de reseteo de contraseña enviado a {}", to);
        } catch (Exception e) {
            log.error("Error enviando email de reseteo de contraseña a {}: {}", to, e.getMessage());
        }
    }
}
