package com.EventProject.security.filters;

import com.EventProject.security.jwt.JwtUtils;
import com.EventProject.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta en cada petición (excepto login).
 * Si la petición lleva header "Authorization: Bearer &lt;token&gt;", valida el JWT,
 * carga el UserDetails y establece la autenticación en el SecurityContext para el resto de la cadena.
 */
@Component
@Slf4j
public class JwtAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * Determina si el filtro debe ejecutarse para esta petición.
     * Este método se ejecuta ANTES de doFilterInternal, por lo que si retorna true,
     * el filtro no se ejecutará en absoluto.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        boolean shouldNotFilter = requestURI.equals("/login") ||
                                  requestURI.equals("/createUser") ||
                                  requestURI.startsWith("/api/auth/") ||
                                  requestURI.startsWith("/api/password/") ||
                                  requestURI.equals("/reset-password.html");
        
        log.debug("shouldNotFilter para {}: {}", requestURI, shouldNotFilter);
        
        return shouldNotFilter;
    }

    /**
     * Lee el token del header Authorization; si es válido, obtiene el username,
     * carga el usuario y establece la autenticación en el contexto para que Spring Security considere la petición autenticada.
     */
    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
                                    @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String tokenHeader = request.getHeader("Authorization");
        
        log.debug("Procesando petición: {} con header Authorization: {}", requestURI, tokenHeader != null ? "presente" : "ausente");

        // Solo procesar si hay un token Bearer
        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
            
            // Limpiar cualquier autenticación previa solo si vamos a procesar un token
            SecurityContextHolder.clearContext();

            String token = tokenHeader.substring("Bearer ".length()).trim();
            
            // Verificar que el token no esté vacío después de extraerlo
            if (token == null || token.isEmpty()) {
                log.warn("Token vacío después de extraer del header Authorization en petición: {}", requestURI);
                filterChain.doFilter(request, response);
                return;
            }

            try {
                if (jwtUtils.validateToken(token)) {
                    String username = jwtUtils.getUsernameFromToken(token);
                    
                    if (username != null && !username.isEmpty()) {
                        try {
                            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                            
                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(
                                        userDetails, 
                                        null, 
                                        userDetails.getAuthorities()
                                    );

                            // Obtener o crear el contexto de seguridad
                            SecurityContext context = SecurityContextHolder.getContext();
                            if (context == null) {
                                context = SecurityContextHolder.createEmptyContext();
                            }
                            
                            // Establecer la autenticación en el contexto
                            context.setAuthentication(authentication);
                            SecurityContextHolder.setContext(context);
                            
                            log.info("Autenticación establecida para usuario: {} en petición: {} con autoridades: {}", 
                                    username, requestURI, userDetails.getAuthorities());
                            
                            // Verificar que la autenticación se estableció correctamente
                            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                            if (auth != null && auth.isAuthenticated()) {
                                log.debug("Verificación: SecurityContext tiene autenticación establecida y está autenticada para petición: {}", requestURI);
                            } else {
                                log.error("ERROR: SecurityContext NO tiene autenticación válida después de establecerla para petición: {}", requestURI);
                                SecurityContextHolder.clearContext();
                            }
                        } catch (UsernameNotFoundException e) {
                            log.error("Usuario no encontrado para el token. Username: {} en petición: {}", username, requestURI);
                            SecurityContextHolder.clearContext();
                        } catch (Exception e) {
                            log.error("Error al cargar usuario para el token. Username: {} en petición: {} - Error: {}", 
                                    username, requestURI, e.getMessage());
                            SecurityContextHolder.clearContext();
                        }
                    } else {
                        log.warn("Username es null o vacío en el token para la petición: {}", requestURI);
                        SecurityContextHolder.clearContext();
                    }
                } else {
                    log.warn("Token inválido o expirado para la petición: {}", requestURI);
                    SecurityContextHolder.clearContext();
                }
            } catch (Exception e) {
                log.error("Error al procesar el token JWT para la petición {}: {}", requestURI, e.getMessage());
                SecurityContextHolder.clearContext();
            }
        } else {
            log.debug("No se encontró header Authorization en la petición: {}", requestURI);
            // Si no hay token, no hacer nada y dejar que Spring Security maneje la autorización
            // No limpiar el contexto aquí para no interferir con otros filtros
        }
        
        // Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
