package com.EventProject.Service;

import com.EventProject.Entity.UserEntity;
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
}
