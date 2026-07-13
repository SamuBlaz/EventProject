package com.EventProject.security.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;

/**
 * Aplica límites por IP sobre endpoints públicos sensibles para reducir abuso.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final RateLimitRule CREATE_USER_RULE =
            new RateLimitRule(HttpMethod.POST.name(), "/createUser", 5, Duration.ofHours(1));
    private static final RateLimitRule LOGIN_RULE =
            new RateLimitRule(HttpMethod.POST.name(), "/login", 10, Duration.ofMinutes(1));
    private static final RateLimitRule GOOGLE_AUTH_RULE =
            new RateLimitRule(HttpMethod.POST.name(), "/api/auth/google", 10, Duration.ofMinutes(1));
    private static final RateLimitRule PASSWORD_FORGOT_RULE =
            new RateLimitRule(HttpMethod.POST.name(), "/api/password/forgot", 3, Duration.ofMinutes(15));

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    public RateLimitFilter(RateLimitService rateLimitService, ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        RateLimitRule rule = resolveRule(request);
        if (rule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String key = buildRateLimitKey(request, rule);
        RateLimitService.RateLimitDecision decision = rateLimitService.tryConsume(key, rule.maxRequests(), rule.window());
        if (!decision.allowed()) {
            writeRateLimitResponse(response, decision);
            return;
        }

        response.setHeader("X-RateLimit-Limit", String.valueOf(rule.maxRequests()));
        response.setHeader("X-RateLimit-Window-Seconds", String.valueOf(rule.window().toSeconds()));
        filterChain.doFilter(request, response);
    }

    private RateLimitRule resolveRule(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (matches(method, path, CREATE_USER_RULE)) {
            return CREATE_USER_RULE;
        }
        if (matches(method, path, LOGIN_RULE)) {
            return LOGIN_RULE;
        }
        if (matches(method, path, GOOGLE_AUTH_RULE)) {
            return GOOGLE_AUTH_RULE;
        }
        if (matches(method, path, PASSWORD_FORGOT_RULE)) {
            return PASSWORD_FORGOT_RULE;
        }
        return null;
    }

    private boolean matches(String method, String path, RateLimitRule rule) {
        return rule.method().equalsIgnoreCase(method) && rule.path().equals(path);
    }

    private String buildRateLimitKey(HttpServletRequest request, RateLimitRule rule) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        String clientIp = (forwardedFor != null && !forwardedFor.isBlank())
                ? forwardedFor.split(",")[0].trim()
                : request.getRemoteAddr();
        return rule.method() + ":" + rule.path() + ":" + clientIp;
    }

    private void writeRateLimitResponse(HttpServletResponse response, RateLimitService.RateLimitDecision decision)
            throws IOException {
        response.setStatus(429);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(decision.retryAfterSeconds()));
        response.setHeader("X-RateLimit-Limit", String.valueOf(decision.maxRequests()));
        response.setHeader("X-RateLimit-Window-Seconds", String.valueOf(decision.window().toSeconds()));
        response.getWriter().write(objectMapper.writeValueAsString(Map.of(
                "error", "Has superado el limite de peticiones para este endpoint. Intentalo de nuevo mas tarde."
        )));
        response.getWriter().flush();
    }

    private record RateLimitRule(String method, String path, int maxRequests, Duration window) {
    }
}
