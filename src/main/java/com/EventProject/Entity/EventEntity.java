package com.EventProject.Entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
 * Entidad JPA que representa un evento (partido, quedada, etc.).
 * equals/hashCode solo por id para evitar lazy load al usarse en Sets (ej. joinedEvents).
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "event")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Size(max = 20)
    private String title;

    @NotBlank
    @Size(max = 50)
    private String description;

    @NotBlank
    @Size(max = 50)
    private String location;

    /** Fecha y hora para la que está programado el evento. Tras pasar, se borra automáticamente. */
    @NotNull
    private LocalDateTime eventDateTime;

    @NotNull
    private Integer maxPlayers;

    @ManyToOne
    @JoinColumn(name = "sport_id", nullable = false)
    private SportEntity deporte;

    /** Usuario que creó el evento. Cuenta como unido por defecto (opción A), no está en participants. */
    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private UserEntity creator;

    /** Usuarios que se han unido al evento (tabla user_events). No incluye al creador. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_events",
            joinColumns = @JoinColumn(name = "event_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "user_id"}))
    @Builder.Default
    private Set<UserEntity> participants = new HashSet<>();

}
