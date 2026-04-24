package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "test-secret-key-minst-256-bit-lang-for-ci");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMillis", 60_000L);
    }

    @Test
    void generateValidateAndExtractUsername() {
        String token = jwtTokenProvider.generateToken("anna", "USER");

        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("anna", jwtTokenProvider.extractUsername(token));
    }

    @Test
    void validateTokenReturnsFalseForTamperedToken() {
        String token = jwtTokenProvider.generateToken("anna", "USER");
        String tamperedToken = token.substring(0, token.length() - 1) + "x";

        assertFalse(jwtTokenProvider.validateToken(tamperedToken));
    }
}
