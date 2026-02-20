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
 * Clase principal de la aplicación Spring Boot.
 * Arranca el contexto y opcionalmente ejecuta código al iniciar (crear usuario de prueba).
 */
@SpringBootApplication
@EnableScheduling
public class EventProjectApplication {

	/**
	 * Punto de entrada: inicia la aplicación Spring Boot.
	 */
	public static void main(String[] args) {
		SpringApplication.run(EventProjectApplication.class, args);
	}

	/*@Autowired
	PasswordEncoder passwordEncoder;
	@Autowired
	UserRepository userRepository;
	*/
	/**
	 * Se ejecuta al arrancar la aplicación: crea y guarda un usuario de prueba
	 * (samu / 123456) con contraseña cifrada para poder hacer login en desarrollo.
	 */
	/*@Bean
	CommandLineRunner init() {
		return args -> {

			UserEntity user = UserEntity.builder()
					.email("samu@gmail.com")
					.username("samu")
					.password(passwordEncoder.encode("123456"))
					.build();

			userRepository.save(user);
		};
	}*/

}
