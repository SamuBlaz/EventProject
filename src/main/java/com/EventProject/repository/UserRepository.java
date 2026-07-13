package com.EventProject.repository;

import com.EventProject.entity.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de acceso a datos de usuarios.
 * Hereda CRUD (save, findById, delete, etc.) y añade búsqueda por nombre de usuario para el login.
 */
@Repository
public interface UserRepository extends CrudRepository<UserEntity, Long> {

    /** Busca un usuario por nombre de usuario (usado en autenticación). 
     * Si hay múltiples usuarios con el mismo username, devuelve el primero encontrado. */
    Optional<UserEntity> findFirstByUsername(String username);

    List<UserEntity> findByUsernameContainingIgnoreCase(String username);

    /** Busca un usuario por email (usado en login con Google para vincular o crear cuenta). */
    Optional<UserEntity> findByEmail(String email);

    /** Busca un usuario por el subject (sub) del ID Token de Google. */
    Optional<UserEntity> findByGoogleSub(String googleSub);

    /** Busca un usuario por token de reseteo de contraseña. */
    Optional<UserEntity> findByPasswordResetToken(String passwordResetToken);
    
}

