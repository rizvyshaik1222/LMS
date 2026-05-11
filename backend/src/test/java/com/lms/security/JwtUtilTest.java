package com.lms.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secretKey",
                "8a9b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f9");
    }

    @Test
    void generateToken_ReturnsNonNull() {
        String token = jwtUtil.generateToken("test@test.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsername_ReturnsCorrectEmail() {
        String email = "test@test.com";
        String token = jwtUtil.generateToken(email);

        String extracted = jwtUtil.extractUsername(token);

        assertEquals(email, extracted);
    }

    @Test
    void validateToken_ReturnsTrueForValidToken() {
        String email = "test@test.com";
        String token = jwtUtil.generateToken(email);

        UserDetails userDetails = new User(email, "password", Collections.emptyList());

        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    void extractExpiration_ReturnsFutureDate() {
        String token = jwtUtil.generateToken("test@test.com");

        Date expiration = jwtUtil.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()), "Token expiration should be in the future");
    }
}
