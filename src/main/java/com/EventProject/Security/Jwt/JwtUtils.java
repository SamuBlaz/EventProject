package com.EventProject.Security.Jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Comment;
import org.hibernate.dialect.function.SybaseTruncFunction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

/**
 * Utilidades para generar, validar y leer tokens JWT.
 * Usa la clave y el tiempo de expiración configurados en application.properties.
 */
@Component
@Slf4j
public class JwtUtils {

    @Value("${jwt.secret.key}")
    private String secretKey;
    @Value("${jwt.time.expiration}")
    private String timeExpiration;

    /** Genera un token JWT con el username como subject y la expiración configurada. */
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + Long.parseLong(timeExpiration)))
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** Comprueba que el token sea válido (firma y no expirado). Devuelve false si falla. */
    public Boolean validateToken(String token) {
        try {
            if (token == null || token.isEmpty() || token.isBlank()) {
                log.warn("Token es null, vacío o solo espacios en blanco");
                return false;
            }
            
            // Verificar formato básico del JWT (debe tener al menos 2 puntos)
            long dotCount = token.chars().filter(ch -> ch == '.').count();
            if (dotCount < 2) {
                log.warn("Token con formato inválido: debe tener 2 puntos separadores. Encontrados: {}", dotCount);
                return false;
            }
            
            Jwts.parser().setSigningKey(getSecretKey())
                    .build().parseClaimsJws(token)
                    .getBody();
            return true;
        } catch (Exception e) {
            log.error("Token inválido: {}", e.getMessage());
            return false;
        }
    }

    /** Obtiene el username (subject) del token. */
    public String getUsernameFromToken(String token) {
        return getClaim(token, Claims::getSubject);
    }

    /** Obtiene un claim del token aplicando la función indicada (ej. getSubject, getExpiration). */
    public <T> T getClaim(String token, Function<Claims, T> cLaimsTFuncion){
        if (token == null || token.isEmpty() || token.isBlank()) {
            throw new IllegalArgumentException("Token no puede ser null o vacío");
        }
        Claims claims = extractClaimsJws(token);
        return cLaimsTFuncion.apply(claims);
    }

    /** Parsea el token y devuelve todos los claims (payload). */
    public Claims extractClaimsJws(String token) {
        if (token == null || token.isEmpty() || token.isBlank()) {
            throw new IllegalArgumentException("Token no puede ser null o vacío");
        }
        return Jwts.parser().setSigningKey(getSecretKey())
                .build().parseClaimsJws(token)
                .getBody();
    }

    /** Convierte la clave secreta en base64 a Key para firmar/verificar el JWT. */
    public Key getSecretKey() {
        byte [] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }


}
