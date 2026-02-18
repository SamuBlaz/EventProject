package com.EventProject.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonManagedReference;


import java.util.Set;

/**
 * Entidad JPA que representa un usuario en base de datos.
 * Almacena datos de login, rol y relaciones con eventos (creados, en los que participa, deportes).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "user")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    /** ID único de Google (sub del ID Token). Usado para login OAuth2 / Sign-in con Google. Null si el usuario se registró solo con email/contraseña. */
    @Column(unique = true, nullable = true)
    private String googleSub;

    /** Eventos que ha creado este usuario (tabla intermedia user_events). */
    @OneToMany(fetch = FetchType.EAGER, targetEntity = EventEntity.class,  cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_events",
            joinColumns =  @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "event_id"))
    private Set<EventEntity> createdEvents;

    /** Rol del usuario (USER, ADMIN) para autorización. */
    @Enumerated(EnumType.STRING)
    private ERole role;

    @ManyToMany
    @JoinTable(
            name = "user_sport", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "user_id"), // Columna para la clave foránea de user
            inverseJoinColumns = @JoinColumn(name = "sport_id"))// Columna para la clave foránea de sport
    private Set<SportEntity> sport;


}
