package com.EventProject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Clase principal de la aplicación Spring Boot (EventProject).
 * {@link EnableScheduling} habilita tareas programadas (p. ej. borrado de eventos pasados).
 * {@link EnableAsync} habilita el envío asíncrono de correos.
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class EventProjectApplication {

	/** Punto de entrada: inicia la aplicación. */
	public static void main(String[] args) {
		SpringApplication.run(EventProjectApplication.class, args);
	}


}
