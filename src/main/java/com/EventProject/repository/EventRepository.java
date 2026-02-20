package com.EventProject.repository;

import com.EventProject.Entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de acceso a datos de eventos.
 * Hereda operaciones CRUD y JPA (save, findById, findAll, delete, etc.).
 */
@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    List<EventEntity> findByTitleContainingIgnoreCase(String title);

    /** Borra todos los eventos cuya fecha/hora sea anterior a la dada (para limpieza automática). */
    void deleteByEventDateTimeBefore(LocalDateTime dateTime);
}
