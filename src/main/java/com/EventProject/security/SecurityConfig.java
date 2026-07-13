package com.EventProject.security;


import com.EventProject.security.filters.JwtAuthenticationFilter;
import com.EventProject.security.filters.JwtAuthorizationFilter;
import com.EventProject.security.jwt.JwtUtils;
import com.EventProject.security.ratelimit.RateLimitFilter;
import com.EventProject.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security: JWT, filtros de autenticación/autorización,
 * rutas permitidas y codificador de contraseñas.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    UserDetailsServiceImpl userDetailsServiceImpl;
    @Autowired
    JwtUtils jwtUtils;
    @Autowired
    JwtAuthorizationFilter  AuthorizationFilter;
    @Autowired
    RateLimitFilter rateLimitFilter;

    /**
     * Define la cadena de seguridad HTTP: desactiva CSRF, permite /api/user/createUser sin login,
     * exige autenticación al resto, sesión stateless y añade los filtros JWT (login + validación de token).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {

        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtUtils);
        jwtAuthenticationFilter.setAuthenticationManager(authenticationManager);
        jwtAuthenticationFilter.setFilterProcessesUrl("/login");


        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/createUser").permitAll();
                    auth.requestMatchers("/api/auth/**").permitAll();
                    auth.requestMatchers("/api/password/**").permitAll();
                    auth.requestMatchers("/login").permitAll();
                    // Página estática para reset de contraseña (se abre desde el email)
                    auth.requestMatchers("/reset-password.html").permitAll();
                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> {
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                })
                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                // El filtro de autorización debe ejecutarse ANTES del filtro de autenticación
                // para validar tokens JWT en todas las peticiones protegidas
                .addFilterBefore(AuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();

    }

    /** Codificador de contraseñas (BCrypt) para guardar y validar contraseñas. */
    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager que usa UserDetailsServiceImpl y el PasswordEncoder
     * para validar usuario/contraseña en el login.
     */
    @Bean
    public AuthenticationManager authenticationManagerBean(HttpSecurity httpSecurity, PasswordEncoder passwordEncoder) throws Exception {

        return  httpSecurity.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(userDetailsServiceImpl)
                .passwordEncoder(passwordEncoder)
                .and().build();

    }

    /*public static void main(String[] args) {

        System.out.println(new BCryptPasswordEncoder().encode("1234"));
    }*/
}

