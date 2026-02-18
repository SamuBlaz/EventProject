package com.EventProject.repository;

import com.EventProject.Entity.ESport;
import com.EventProject.Entity.SportEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de acceso a datos de deportes.
 */
@Repository
public interface SportRepository extends CrudRepository<SportEntity, Long> {

    /** Busca un deporte por su nombre (enum ESport). */
    Optional<SportEntity> findByName(ESport name);

}
