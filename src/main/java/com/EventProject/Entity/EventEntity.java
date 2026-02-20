package com.EventProject.Entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Entidad JPA que representa un evento (partido, quedada, etc.).
 * Incluye título, descripción, ubicación, deporte, creador y participantes.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "event")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @ManyToOne
    @JoinColumn(name = "sport_id", nullable = false)
    private SportEntity deporte;

    /** Usuario que creó el evento. */
    
    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private UserEntity creator;

}
