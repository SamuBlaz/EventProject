package com.EventProject;

import com.EventProject.Entity.UserEntity;
import com.EventProject.repository.EventRepository;
import com.EventProject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Clase principal de la aplicación Spring Boot (EventProject).
 * Arranca el contexto; {@link EnableScheduling} habilita tareas programadas (p. ej. borrado de eventos pasados).
 */
@SpringBootApplication
@EnableScheduling
public class EventProjectApplication {

	/** Punto de entrada: inicia la aplicación. */
	public static void main(String[] args) {
		SpringApplication.run(EventProjectApplication.class, args);
	}


}
