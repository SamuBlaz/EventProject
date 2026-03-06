package com.EventProject.Entity;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO para transferir datos de usuario en la API (crear/actualizar).
 * Usa String en las colecciones (IDs o nombres) en lugar de entidades para no exponer el modelo interno.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    @NotBlank
    private String username;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String role;

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Size(max = 500)
    private String avatarUrl;

    @Size(max = 300)
    private String bio;

    @Size(max = 100)
    private String location;

    private Set<String> createdEvents;

    private Set<String> participatingEvents;

    /** Nombres de deportes (valores del enum ESport) asociados al usuario. */
    private Set<String> deportes;
}
