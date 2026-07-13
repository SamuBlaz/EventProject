package com.EventProject.Security.RateLimit;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitServiceTest {

    @Test
    void blocksWhenRequestCountExceedsConfiguredLimit() {
        RateLimitService service = new RateLimitService();
        Duration window = Duration.ofMinutes(1);

        assertTrue(service.tryConsume("POST:/login:127.0.0.1", 2, window).allowed());
        assertTrue(service.tryConsume("POST:/login:127.0.0.1", 2, window).allowed());
        assertFalse(service.tryConsume("POST:/login:127.0.0.1", 2, window).allowed());
    }
}
