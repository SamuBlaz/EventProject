package com.EventProject.Entity;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventDTO {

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

    private UserEntity creator;




}
