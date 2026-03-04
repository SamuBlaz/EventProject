package com.EventProject.repository;

import com.EventProject.Entity.ESport;
import com.EventProject.Entity.EventEntity;
import com.EventProject.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de acceso a datos de eventos.
 * Hereda operaciones CRUD y JPA (save, findById, findAll, delete, etc.).
 */
@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    List<EventEntity> findByTitleContainingIgnoreCase(String title);

    /** Borra todos los eventos cuya fecha/hora sea anterior a la dada (para limpieza automática). */
    void deleteByEventDateTimeBefore(LocalDateTime dateTime);

    @Query("SELECT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte")
    List<EventEntity> findAllWithParticipants();

    @Query("SELECT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte WHERE LOWER(e.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<EventEntity> findByTitleContainingIgnoreCaseWithParticipants(String title);

    @Query("SELECT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte WHERE e.eventDateTime >= :start AND e.eventDateTime < :end")
    List<EventEntity> findByEventDateTimeBetweenWithParticipants(@Param("start") LocalDateTime start,
                                                                 @Param("end") LocalDateTime end);

    @Query("SELECT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte WHERE e.id = :id")
    Optional<EventEntity> findByIdWithParticipants(Long id);

    /** Eventos en los que el usuario está unido como participante (tabla user_events). */
    @Query("SELECT DISTINCT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte WHERE :user MEMBER OF e.participants")
    List<EventEntity> findByParticipantsContainingWithDetails(@Param("user") UserEntity user);

    /** Eventos filtrados por uno o varios deportes (campo enum ESport en SportEntity.name). */
    @Query("SELECT DISTINCT e FROM EventEntity e LEFT JOIN FETCH e.participants LEFT JOIN FETCH e.creator LEFT JOIN FETCH e.deporte WHERE e.deporte.name IN :sports")
    List<EventEntity> findByDeporteNameInWithParticipants(@Param("sports") List<ESport> sports);
}
