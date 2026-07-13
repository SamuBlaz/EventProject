package com.EventProject.entity;

import com.EventProject.enums.ERole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un usuario en base de datos.
 * equals/hashCode solo por id para evitar lazy load en colecciones al usarse en Sets (ej. participants).
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "user")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Size(max = 50)
    private String username;

    @Email
    @NotBlank
    @Size(max = 80)
    private String email;

    @NotBlank
    private String password;

    /** Nombre (perfil básico). */
    @Column(length = 50)
    private String firstName;

    /** Apellido (perfil básico). */
    @Column(length = 50)
    private String lastName;

    /** URL de la foto de perfil (p. ej. desde Google). */
    @Column(length = 500)
    private String avatarUrl;

    /** Breve descripción del usuario. */
    @Column(length = 300)
    private String bio;

    /** Ciudad o zona (para filtrar eventos cercanos). */
    @Column(length = 100)
    private String location;

    /** ID único de Google (sub del ID Token). Usado para login OAuth2 / Sign-in con Google. Null si el usuario se registró solo con email/contraseña. */
    @Column(unique = true, nullable = true)
    private String googleSub;

    /** Eventos en los que este usuario participa (se ha unido). Tabla user_events; el creador se identifica por event.creator. */
    @ManyToMany(mappedBy = "participants", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<EventEntity> joinedEvents = new HashSet<>();

    /** Rol del usuario (USER, ADMIN) para autorización. */
    @Enumerated(EnumType.STRING)
    private ERole role;

    @ManyToMany
    @JoinTable(
            name = "user_sport", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "user_id"), // Columna para la clave foránea de user
            inverseJoinColumns = @JoinColumn(name = "sport_id"))// Columna para la clave foránea de sport
    private Set<SportEntity> sport;

    /** Token de reseteo de contraseña (un solo uso). */
    @Column(length = 100)
    private String passwordResetToken;

    /** Fecha/hora de expiración del token de reseteo. */
    private LocalDateTime passwordResetExpiresAt;


}
