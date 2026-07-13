package com.EventProject.controller;

import com.EventProject.dto.*;
import com.EventProject.entity.*;
import com.EventProject.enums.*;
import com.EventProject.repository.EventRepository;
import com.EventProject.repository.SportRepository;
import com.EventProject.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controlador REST de eventos.
 * Incluye visibilidad de usuarios unidos (maxPlayers, joinedCount, participants) en las respuestas.
 */
@RestController
public class EventController {
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SportRepository sportRepository;

    /**
     * Mapea EventEntity a EventDTO con visibilidad: maxPlayers, joinedCount (1 creador + participantes), participants.
     */
    private EventDTO toEventDTO(EventEntity e) {
        int max = e.getDeporte() != null ? e.getDeporte().getName().getMaxPlayers() : 0;
        int joined = 1 + (e.getParticipants() != null ? e.getParticipants().size() : 0);
        List<ParticipantDTO> list = e.getParticipants() == null ? new ArrayList<>()
                : e.getParticipants().stream()
                .map(u -> new ParticipantDTO(u.getId(), u.getUsername()))
                .collect(Collectors.toList());
        EventDTO dto = new EventDTO();
        dto.setId(e.getId());
        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setLocation(e.getLocation());
        dto.setEventDateTime(e.getEventDateTime());
        dto.setDeporte(e.getDeporte() != null ? e.getDeporte().getName().name() : null);
        if (e.getCreator() != null) {
            dto.setCreator(new CreatorDTO(e.getCreator().getId(), e.getCreator().getUsername(), e.getCreator().getEmail()));
        } else {
            dto.setCreator(null);
        }
        dto.setMaxPlayers(max);
        dto.setJoinedCount(joined);
        dto.setParticipants(list);
        return dto;
    }

    /** Crea un evento; el usuario autenticado queda como creador. Valida título, descripción, ubicación, eventDateTime y deporte. */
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
               .maxPlayers(eventDTO.getMaxPlayers())
               .deporte(sport)
               .creator(creator)
               .build();

       eventRepository.save(event);
       EventEntity saved = eventRepository.findByIdWithParticipants(event.getId()).orElse(event);
       return ResponseEntity.ok(toEventDTO(saved));
    }

    /** Lista eventos; si title no está vacío, filtra por título (insensible a mayúsculas). */
    @GetMapping("/findEvent/{title}")
    public ResponseEntity<?> findEventByTitle(@PathVariable String title) {
        List<EventEntity> list;
        if (title == null || title.isBlank()) {
            list = eventRepository.findAllWithParticipants();
        } else {
            list = eventRepository.findByTitleContainingIgnoreCaseWithParticipants(title);
        }
        return ResponseEntity.ok(list.stream().map(this::toEventDTO).collect(Collectors.toList()));
    }

    /** Devuelve todos los eventos con participantes y creador cargados. */
    @GetMapping("/findAllEvents")
    public ResponseEntity<?> findAllEvents() {
        List<EventEntity> events = eventRepository.findAllWithParticipants();
        return ResponseEntity.ok(events.stream().map(this::toEventDTO).collect(Collectors.toList()));
    }

    /**
     * Lista eventos filtrando por la fecha de celebración (día completo).
     * Parámetro `date` en formato ISO `yyyy-MM-dd` (ej: 2026-03-04).
     */
    @GetMapping("/events/byDate")
    public ResponseEntity<?> findEventsByDate(@RequestParam("date") String date) {
        if (date == null || date.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El parámetro 'date' es obligatorio (formato yyyy-MM-dd)");
        }
        LocalDate localDate;
        try {
            localDate = LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Formato de fecha inválido. Use yyyy-MM-dd, por ejemplo: 2026-03-04");
        }

        LocalDateTime start = localDate.atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        List<EventEntity> events = eventRepository.findByEventDateTimeBetweenWithParticipants(start, end);
        return ResponseEntity.ok(events.stream().map(this::toEventDTO).collect(Collectors.toList()));
    }

    /**
     * Lista eventos filtrando por uno o varios deportes.
     * Parámetro `sports` (repetible) con valores del enum ESport, por ejemplo:
     * /events/bySport?sports=FUTBOL&sports=PADEL
     * Si no se envía ningún deporte, devuelve todos los eventos.
     */
    @GetMapping("/events/bySport")
    public ResponseEntity<?> findEventsBySport(@RequestParam(name = "sports", required = false) List<String> sports) {
        if (sports == null || sports.isEmpty()) {
            List<EventEntity> all = eventRepository.findAllWithParticipants();
            return ResponseEntity.ok(all.stream().map(this::toEventDTO).collect(Collectors.toList()));
        }

        List<ESport> sportEnums = new ArrayList<>();
        for (String s : sports) {
            if (s == null || s.isBlank()) {
                continue;
            }
            try {
                sportEnums.add(ESport.valueOf(s.toUpperCase()));
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Deporte inválido: " + s + ". Valores válidos: FUTBOL, BALONCESTO, FUTBOL_SALA, PADEL, TENIS, GIMNASIO");
            }
        }

        if (sportEnums.isEmpty()) {
            List<EventEntity> all = eventRepository.findAllWithParticipants();
            return ResponseEntity.ok(all.stream().map(this::toEventDTO).collect(Collectors.toList()));
        }

        List<EventEntity> events = eventRepository.findByDeporteNameInWithParticipants(sportEnums);
        return ResponseEntity.ok(events.stream().map(this::toEventDTO).collect(Collectors.toList()));
    }

    /**
     * Eventos en los que el usuario de la sesión se ha unido como participante.
     */
    @GetMapping("/events/joined")
    public ResponseEntity<?> getEventsJoinedByCurrentUser() {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autenticado");
        }
        String username = authentication.getName();
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Username no disponible");
        }
        UserEntity user = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<EventEntity> events = eventRepository.findByParticipantsContainingWithDetails(user);
        return ResponseEntity.ok(events.stream().map(this::toEventDTO).collect(Collectors.toList()));
    }

    /** Actualiza un evento por id; solo el creador puede hacerlo. Sobrescribe título, descripción, ubicación, eventDateTime y opcionalmente deporte. */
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

        Optional<EventEntity> eventOpt = eventRepository.findByIdWithParticipants(Long.valueOf(id));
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
                .creator(existingEvent.getCreator())
                .deporte(sport)
                .participants(existingEvent.getParticipants() != null ? existingEvent.getParticipants() : new java.util.HashSet<>())
                .build();

        EventEntity saved = eventRepository.save(eventUpdated);
        EventEntity withParticipants = eventRepository.findByIdWithParticipants(saved.getId()).orElse(saved);
        return ResponseEntity.ok(toEventDTO(withParticipants));
    }

    /**
     * Unirse a un evento. El creador no se añade a participants (opción A); cuenta como unido por defecto.
     */
    @PostMapping("/event/join/{eventId}")
    public ResponseEntity<?> joinEvent(@PathVariable Long eventId) {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autenticado");
        }
        String username = authentication.getName();
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Username no disponible");
        }
        UserEntity user = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Optional<EventEntity> eventOpt = eventRepository.findByIdWithParticipants(eventId);
        if (eventOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Evento no encontrado");
        }
        EventEntity event = eventOpt.get();
        if (event.getCreator().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El creador ya está en el evento");
        }
        boolean alreadyJoined = event.getParticipants().stream().anyMatch(p -> p.getId().equals(user.getId()));
        if (alreadyJoined) {
            EventEntity current = eventRepository.findByIdWithParticipants(eventId).orElse(event);
            return ResponseEntity.ok(toEventDTO(current));
        }
        int maxPlayers = event.getDeporte() != null ? event.getDeporte().getName().getMaxPlayers() : Integer.MAX_VALUE;
        int joined = 1 + event.getParticipants().size();
        if (joined >= maxPlayers) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El evento está completo (" + maxPlayers + " plazas)");
        }
        try {
            event.getParticipants().add(user);
            eventRepository.save(event);
        } catch (DataIntegrityViolationException e) {
            // Ya estaba en la tabla (doble petición o race): devolver estado actual
        }
        EventEntity updated = eventRepository.findByIdWithParticipants(eventId).orElse(event);
        return ResponseEntity.ok(toEventDTO(updated));
    }

    /**
     * Salir de un evento (solo participantes; el creador no está en participants).
     * El front no muestra el botón al creador ni a quien no se ha unido.
     */
    @DeleteMapping("/event/leave/{eventId}")
    public ResponseEntity<?> leaveEvent(@PathVariable Long eventId) {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autenticado");
        }
        String username = authentication.getName();
        if (username == null || username.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Username no disponible");
        }
        UserEntity user = userRepository.findFirstByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Optional<EventEntity> eventOpt = eventRepository.findByIdWithParticipants(eventId);
        if (eventOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Evento no encontrado");
        }
        EventEntity event = eventOpt.get();
        if (event.getCreator().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("El creador no puede salir del evento por este endpoint");
        }
        boolean wasParticipant = event.getParticipants().removeIf(p -> p.getId().equals(user.getId()));
        if (!wasParticipant) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No estás unido a este evento");
        }
        eventRepository.save(event);
        EventEntity updated = eventRepository.findByIdWithParticipants(eventId).orElse(event);
        return ResponseEntity.ok(toEventDTO(updated));
    }

    /** Elimina un evento por id; solo el creador puede eliminarlo. */
    @DeleteMapping("/deleteEvent/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable String id) {
        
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
