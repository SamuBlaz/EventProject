package com.EventProject.Entity;

/**
 * Enum con los roles de usuario en la aplicación.
 * Se usa en UserEntity y se convierte a autoridades Spring Security (ROLE_USER, ROLE_ADMIN).
 */
public enum ERole {
    USER,
    ADMIN,
}
