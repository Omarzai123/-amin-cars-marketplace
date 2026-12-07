package com.amincars.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void accessTokenRoundTrip() {
        JwtService svc = new JwtService("01234567890123456789012345678901", "15m", "14d");
        String t = svc.generateAccessToken("user@example.com");
        assertTrue(svc.isValid(t));
        assertEquals("user@example.com", svc.extractSubject(t));
    }
    
    @Test
    void refreshTokenRoundTrip() {
        JwtService svc = new JwtService("01234567890123456789012345678901", "15m", "14d");
        String t = svc.generateRefreshToken("user@example.com");
        assertTrue(svc.isValid(t));
        assertEquals("user@example.com", svc.extractSubject(t));
    }

    @Test
    void invalidToken() {
        JwtService svc = new JwtService("01234567890123456789012345678901", "15m", "14d");
        assertFalse(svc.isValid("not.a.token"));
    }
}
