package com.EventProject.Entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para crear/actualizar eventos y para respuestas de la API.
 * Incluye maxPlayers, joinedCount y participants en las respuestas (solo lectura).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventDTO {

    private Long id;
    @NotBlank
    private String title;
    @NotBlank
    private String description;
    @NotBlank
    private String location;

    /** Fecha y hora del evento (ISO-8601). Tras pasar, el evento se borra automáticamente. */
    @NotNull
    private LocalDateTime eventDateTime;

    /** Nombre del deporte como string (valores del enum ESport: FUTBOL, BALONCESTO, etc.) */
    private String deporte;

    /** Creador del evento (solo id, username, email). */
    private CreatorDTO creator;

    /** Máximo de jugadores (del deporte). Solo en respuesta. */
    private Integer maxPlayers;
    /** Usuarios unidos = 1 (creador) + participantes. Solo en respuesta. */
    private Integer joinedCount;
    /** Lista de usuarios que se han unido (no incluye al creador). Solo en respuesta. */
    private List<ParticipantDTO> participants;
}
