package com.carplatform.carexportplatform.service;

import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        byte[] secretBytes = new byte[32];
        java.util.Arrays.fill(secretBytes, (byte) 1);

        String secret = Base64.getEncoder().encodeToString(secretBytes);

        ReflectionTestUtils.setField(jwtService, "secret", secret);
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);

    }

    @Test
    void generateTokenShouldReturnValidToken() {
        String email = "test@example.com";

        String token = jwtService.generateToken(email);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void extractEmailShouldReturnCorrectEmail() {
        String email = "test@example.com";

        String token = jwtService.generateToken(email);

        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    @Test
    void extractEmailShouldThrowExceptionForInvalidSignature() {
        JwtService anotherJwtService = new JwtService();

        byte[] anotherSecretBytes = new byte[32];
        java.util.Arrays.fill(anotherSecretBytes, (byte) 2);

        String anotherSecret = Base64.getEncoder()
                .encodeToString(anotherSecretBytes);

        ReflectionTestUtils.setField(anotherJwtService, "secret", anotherSecret);
        ReflectionTestUtils.setField(anotherJwtService, "expiration", 86400000L);

        String token = anotherJwtService.generateToken("test@example.com");

        assertThrows(
                JwtException.class,
                () -> jwtService.extractEmail(token)
        );
    }

    @Test
    void extractEmailShouldThrowExceptionForExpiredToken() {
        JwtService expiredJwtService = new JwtService();

        byte[] secretBytes = new byte[32];
        java.util.Arrays.fill(secretBytes, (byte) 1);

        String secret = Base64.getEncoder().encodeToString(secretBytes);

        ReflectionTestUtils.setField(expiredJwtService, "secret", secret);
        ReflectionTestUtils.setField(expiredJwtService, "expiration", -1000L);

        String token = expiredJwtService.generateToken("test@example.com");

        assertThrows(
                JwtException.class,
                () -> jwtService.extractEmail(token)
        );
    }
}
