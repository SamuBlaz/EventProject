package com.EventProject.Controller;

import com.EventProject.Entity.*;
import com.EventProject.repository.EventRepository;
import com.EventProject.repository.SportRepository;
import com.EventProject.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador REST de eventos.
 * Pendiente de implementar endpoints (crear, listar, editar, eliminar eventos, etc.).
 */
@RestController
public class EventController {
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SportRepository sportRepository;
    @PostMapping("/createEvent")
    public ResponseEntity<?> createEvent(@Valid @RequestBody EventDTO eventDTO) {
        
        // Verificar que hay autenticación en el contexto
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No hay autenticación en el contexto de seguridad");
        }
        
        if (!authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("La autenticación no está marcada como autenticada");
        }

        String username = authentication.getName();
        
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No se pudo obtener el username del contexto de seguridad");
        }

        UserEntity creator = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Buscar el deporte por nombre (enum ESport)
        if (eventDTO.getDeporte() == null || eventDTO.getDeporte().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El campo 'deporte' es obligatorio");
        }

        // Validar el tamaño del título (máximo 20 caracteres)
        if (eventDTO.getTitle() != null && eventDTO.getTitle().length() > 20) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El título no puede exceder 20 caracteres. Longitud actual: " + eventDTO.getTitle().length());
        }

        // Validar el tamaño de la descripción (máximo 50 caracteres)
        if (eventDTO.getDescription() != null && eventDTO.getDescription().length() > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La descripción no puede exceder 50 caracteres. Longitud actual: " + eventDTO.getDescription().length());
        }

        // Validar el tamaño de la ubicación (máximo 50 caracteres)
        if (eventDTO.getLocation() != null && eventDTO.getLocation().length() > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La ubicación no puede exceder 50 caracteres. Longitud actual: " + eventDTO.getLocation().length());
        }

        if (eventDTO.getEventDateTime() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El campo 'eventDateTime' es obligatorio (formato ISO-8601, ej: 2026-02-20T14:30:00)");
        }

        ESport sportEnum;
        try {
            sportEnum = ESport.valueOf(eventDTO.getDeporte().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Deporte inválido: " + eventDTO.getDeporte() + ". Valores válidos: FUTBOL, BALONCESTO, FUTBOL_SALA, PADEL, TENIS, GIMNASIO");
        }

        // Buscar o crear el SportEntity
        SportEntity sport = sportRepository.findByName(sportEnum)
                .orElseGet(() -> {
                    // Si no existe, crear uno nuevo
                    SportEntity newSport = SportEntity.builder()
                            .name(sportEnum)
                            .build();
                    return sportRepository.save(newSport);
                });

       EventEntity event = EventEntity.builder()
               .title(eventDTO.getTitle())
               .description(eventDTO.getDescription())
               .location(eventDTO.getLocation())
               .eventDateTime(eventDTO.getEventDateTime())
               .deporte(sport)
               .creator(creator)
               .build();

       eventRepository.save(event);
       return ResponseEntity.ok(event);
    }

    //lanzar el endpoint cada vez que añadimos mas caracteres de busqueda en el front
    @GetMapping("/findEvent/{title}")
    public ResponseEntity<?> findEventByTitle(@PathVariable String title) {
        List<EventEntity> list;
        if (title == null || title.isBlank()) {
            list = (List<EventEntity>) eventRepository.findAll();
        } else {
            list = eventRepository.findByTitleContainingIgnoreCase(title);
        }
        return ResponseEntity.ok(list);

    }

    /**
     * Obtiene todos los eventos.
     */
    @GetMapping("/findAllEvents")
    public ResponseEntity<?> findAllEvents() {
        List<EventEntity> events = (List<EventEntity>) eventRepository.findAll();
        return ResponseEntity.ok(events);
    }

    //obtiene los datos previos del evento y realiza el update
    // modificando esos datos(esto sobreescribe el evento)
    @PutMapping("/updateEvent/{id}")
    public ResponseEntity<?> updateEvent(@PathVariable String id, @Valid @RequestBody EventDTO eventDTO) {
        
        // Verificar que hay autenticación en el contexto
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No hay autenticación en el contexto de seguridad");
        }
        
        if (!authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("La autenticación no está marcada como autenticada");
        }

        String username = authentication.getName();
        
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No se pudo obtener el username del contexto de seguridad");
        }

        UserEntity currentUser = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verificar que el evento existe
        Optional<EventEntity> eventOpt = eventRepository.findById(Long.valueOf(id));
        if (eventOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found");
        }

        EventEntity existingEvent = eventOpt.get();
        
        // Validar que solo el creador puede actualizar el evento
        if (!existingEvent.getCreator().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Solo el creador del evento puede actualizarlo");
        }

        // Validar el tamaño del título (máximo 20 caracteres)
        if (eventDTO.getTitle() != null && eventDTO.getTitle().length() > 20) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El título no puede exceder 20 caracteres. Longitud actual: " + eventDTO.getTitle().length());
        }

        // Validar el tamaño de la descripción (máximo 50 caracteres)
        if (eventDTO.getDescription() != null && eventDTO.getDescription().length() > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La descripción no puede exceder 50 caracteres. Longitud actual: " + eventDTO.getDescription().length());
        }

        // Validar el tamaño de la ubicación (máximo 50 caracteres)
        if (eventDTO.getLocation() != null && eventDTO.getLocation().length() > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("La ubicación no puede exceder 50 caracteres. Longitud actual: " + eventDTO.getLocation().length());
        }

        LocalDateTime eventDateTime = eventDTO.getEventDateTime() != null
                ? eventDTO.getEventDateTime()
                : existingEvent.getEventDateTime();
        if (eventDateTime == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El campo 'eventDateTime' es obligatorio");
        }

        // Buscar el deporte si se proporciona uno nuevo
        SportEntity sport = existingEvent.getDeporte(); // Mantener el deporte original por defecto
        if (eventDTO.getDeporte() != null && !eventDTO.getDeporte().isBlank()) {
            try {
                ESport sportEnum = ESport.valueOf(eventDTO.getDeporte().toUpperCase());
                sport = sportRepository.findByName(sportEnum)
                        .orElseGet(() -> {
                            SportEntity newSport = SportEntity.builder()
                                    .name(sportEnum)
                                    .build();
                            return sportRepository.save(newSport);
                        });
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Deporte inválido: " + eventDTO.getDeporte());
            }
        }

        EventEntity eventUpdated = EventEntity.builder()
                .id(Long.valueOf(id))
                .title(eventDTO.getTitle())
                .description(eventDTO.getDescription())
                .location(eventDTO.getLocation())
                .eventDateTime(eventDateTime)
                .creator(existingEvent.getCreator()) // Mantener el creador original
                .deporte(sport)
                .build();

        return ResponseEntity.ok(eventRepository.save(eventUpdated));
    }

    //se realizara borrado de eventos propios, comprobando por creador y sesion
    @DeleteMapping("/deleteEvent")
    public ResponseEntity<?> deleteEvent(@RequestParam String id) {
        
        // Verificar que hay autenticación en el contexto
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No hay autenticación en el contexto de seguridad");
        }
        
        if (!authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("La autenticación no está marcada como autenticada");
        }

        String username = authentication.getName();
        
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No se pudo obtener el username del contexto de seguridad");
        }

        UserEntity currentUser = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verificar que el evento existe
        Optional<EventEntity> eventOpt = eventRepository.findById(Long.parseLong(id));
        if (eventOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found");
        }

        EventEntity event = eventOpt.get();
        
        // Validar que solo el creador puede eliminar el evento
        if (!event.getCreator().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Solo el creador del evento puede eliminarlo");
        }

        eventRepository.deleteById(Long.parseLong(id));
        return ResponseEntity.ok("Event has been deleted");
    }

}
