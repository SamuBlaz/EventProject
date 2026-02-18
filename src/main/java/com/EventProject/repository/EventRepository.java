package com.EventProject.repository;

import com.EventProject.Entity.EventEntity;
import com.EventProject.Entity.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de acceso a datos de eventos.
 * Hereda operaciones CRUD (save, findById, findAll, delete, etc.).
 */

@Repository
public interface EventRepository extends CrudRepository<EventEntity, Long> {

    //List<EventEntity> findByTitle(String title);

    List<EventEntity> findByTitleContainingIgnoreCase(String title);

}
