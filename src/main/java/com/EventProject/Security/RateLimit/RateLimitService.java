package com.EventProject.Security.RateLimit;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limit sencillo en memoria basado en ventana deslizante por clave.
 * Pensado para limitar endpoints públicos expuestos sin añadir infraestructura externa.
 */
@Service
public class RateLimitService {

    private final Map<String, Deque<Instant>> requestsByKey = new ConcurrentHashMap<>();

    public RateLimitDecision tryConsume(String key, int maxRequests, Duration window) {
        Instant now = Instant.now();
        Deque<Instant> timestamps = requestsByKey.computeIfAbsent(key, ignored -> new ArrayDeque<>());

        synchronized (timestamps) {
            Instant cutoff = now.minus(window);
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= maxRequests) {
                Instant oldestAllowed = timestamps.peekFirst();
                long retryAfterSeconds = oldestAllowed == null
                        ? window.toSeconds()
                        : Math.max(1L, Duration.between(now, oldestAllowed.plus(window)).getSeconds());
                return new RateLimitDecision(false, retryAfterSeconds, maxRequests, window);
            }

            timestamps.addLast(now);
            return new RateLimitDecision(true, 0L, maxRequests, window);
        }
    }

    public record RateLimitDecision(boolean allowed, long retryAfterSeconds, int maxRequests, Duration window) {
    }
}
