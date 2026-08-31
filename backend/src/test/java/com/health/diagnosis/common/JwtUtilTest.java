package com.health.diagnosis.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "unit-test-secret-with-at-least-32-characters");
    }

    @Test
    void acceptsValidToken() {
        ReflectionTestUtils.setField(jwtUtil, "expireHours", 1L);
        String token = jwtUtil.generateToken(1L, "tester", 0);
        assertTrue(jwtUtil.verify(token));
    }

    @Test
    void rejectsExpiredToken() {
        ReflectionTestUtils.setField(jwtUtil, "expireHours", -1L);
        String token = jwtUtil.generateToken(1L, "tester", 0);
        assertFalse(jwtUtil.verify(token));
    }
}
