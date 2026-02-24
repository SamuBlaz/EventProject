package com.EventProject.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO ligero para mostrar un usuario unido a un evento (visibilidad "usuarios unidos").
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParticipantDTO {
    private Long id;
    private String username;
}
