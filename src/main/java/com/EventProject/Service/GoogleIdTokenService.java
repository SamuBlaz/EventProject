package com.EventProject.Service;

import com.EventProject.Entity.ERole;
import com.EventProject.Entity.UserEntity;
import com.EventProject.repository.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio para verificar el ID Token de Google (Sign-in con Google desde iOS/web)
 * y obtener o crear el usuario en nuestra base de datos.
 */
@Service
@Slf4j
public class GoogleIdTokenService {

    @Value("${google.client-id:}")
    private String googleClientId;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public GoogleIdTokenService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /**
     * Verifica el ID Token de Google y devuelve el usuario (existente o recién creado).
     * Si el token es inválido o el client-id no está configurado, devuelve Optional vacío.
     */
    public Optional<UserEntity> verifyAndGetOrCreateUser(String idTokenString) {
        if (googleClientId == null || googleClientId.isBlank()) {
            log.warn("Google Client ID no configurado. Añade google.client-id en application.properties.");
            return Optional.empty();
        }

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);
            if (idToken == null) {
                log.warn("ID Token de Google inválido o expirado.");
                return Optional.empty();
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String googleSub = payload.getSubject();
            String email = payload.getEmail();
            String givenName = (String) payload.get("given_name");
            String familyName = (String) payload.get("family_name");
            String name = (String) payload.get("name");
            if (name == null || name.isBlank()) {
                name = givenName != null ? givenName : (email != null ? email.substring(0, email.indexOf('@')) : "user");
            }
            String pictureUrl = (String) payload.get("picture");

            // Buscar por googleSub primero (usuario que ya inició sesión con Google antes)
            Optional<UserEntity> existingBySub = userRepository.findByGoogleSub(googleSub);
            if (existingBySub.isPresent()) {
                return existingBySub;
            }

            // Buscar por email (usuario registrado con email/contraseña: vincular cuenta Google)
            Optional<UserEntity> existingByEmail = userRepository.findByEmail(email);
            if (existingByEmail.isPresent()) {
                UserEntity user = existingByEmail.get();
                user.setGoogleSub(googleSub);
                return Optional.of(userRepository.save(user));
            }

            // Crear nuevo usuario (primera vez con Google)
            String username = email != null ? email.substring(0, email.indexOf('@')) : name;
            if (userRepository.findFirstByUsername(username).isPresent()) {
                username = username + "_" + UUID.randomUUID().toString().substring(0, 8);
            }
            UserEntity newUser = UserEntity.builder()
                    .username(username)
                    .email(email != null ? email : googleSub + "@google.oauth")
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .googleSub(googleSub)
                    .role(ERole.USER)
                    .firstName(givenName)
                    .lastName(familyName)
                    .avatarUrl(pictureUrl)
                    .build();
            newUser = userRepository.save(newUser);
            emailService.sendWelcomeEmail(newUser);
            return Optional.of(newUser);

        } catch (Exception e) {
            log.error("Error verificando ID Token de Google: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
