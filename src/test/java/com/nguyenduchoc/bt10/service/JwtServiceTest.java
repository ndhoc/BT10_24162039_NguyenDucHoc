package com.nguyenduchoc.bt10.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
    private final JwtService service = new JwtService("a-long-test-secret-with-at-least-thirty-two-bytes", 3600000);

    @Test
    void verifiesSignedTokenAndRejectsTampering() {
        String token = service.issue("user@example.test");
        assertEquals("user@example.test", service.verify(token));
        String[] parts = token.split("\\.");
        assertThrows(IllegalArgumentException.class,
                () -> service.verify(parts[0] + "." + parts[1] + ".invalid-signature"));
    }

    @Test
    void rejectsInvalidLifetime() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService("a-long-test-secret-with-at-least-thirty-two-bytes", 0));
    }
}

