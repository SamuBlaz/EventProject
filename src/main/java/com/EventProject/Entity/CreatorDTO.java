package com.EventProject.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO ligero del creador de un evento. Evita serializar UserEntity completo (joinedEvents, sport) y previene ConcurrentModificationException.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatorDTO {
    private Long id;
    private String username;
    private String email;
}
