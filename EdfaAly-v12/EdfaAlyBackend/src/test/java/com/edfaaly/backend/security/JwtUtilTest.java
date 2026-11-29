package com.edfaaly.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String SECRET = "test-secret-key-for-jwt-signing-1234567890";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hour

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", EXPIRATION_MS);
    }

    @Test
    void generateToken_thenExtractUserId_roundTrips() {
        String token = jwtUtil.generateToken(42L, "RIDER");

        assertNotNull(token);
        assertEquals(42L, jwtUtil.extractUserId(token));
    }

    @Test
    void isValid_freshToken_true() {
        String token = jwtUtil.generateToken(1L, "DRIVER");

        assertTrue(jwtUtil.isValid(token));
    }

    @Test
    void isValid_garbageString_false() {
        assertFalse(jwtUtil.isValid("not-a-jwt"));
    }

    @Test
    void isValid_tokenSignedWithDifferentSecret_false() {
        JwtUtil otherUtil = new JwtUtil();
        ReflectionTestUtils.setField(otherUtil, "secret", "a-completely-different-secret-key-0987654321");
        ReflectionTestUtils.setField(otherUtil, "expirationMs", EXPIRATION_MS);

        String foreignToken = otherUtil.generateToken(1L, "RIDER");

        assertFalse(jwtUtil.isValid(foreignToken));
    }

    @Test
    void isValid_expiredToken_false() {
        JwtUtil shortLived = new JwtUtil();
        ReflectionTestUtils.setField(shortLived, "secret", SECRET);
        ReflectionTestUtils.setField(shortLived, "expirationMs", -1000L); // already expired

        String expiredToken = shortLived.generateToken(1L, "RIDER");

        assertFalse(jwtUtil.isValid(expiredToken));
    }
}
