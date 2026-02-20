package com.EventProject.Service;

import com.EventProject.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Tarea programada que borra automáticamente los eventos cuya fecha/hora ya ha pasado.
 */
@Component
public class EventCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(EventCleanupScheduler.class);

    private final EventRepository eventRepository;

    public EventCleanupScheduler(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    /** Ejecuta cada minuto y elimina los eventos con eventDateTime anterior a ahora. */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void deletePastEvents() {
        LocalDateTime now = LocalDateTime.now();
        try {
            eventRepository.deleteByEventDateTimeBefore(now);
            log.debug("Limpieza de eventos pasados ejecutada (antes de {})", now);
        } catch (Exception e) {
            log.error("Error al borrar eventos pasados: {}", e.getMessage());
        }
    }
}
