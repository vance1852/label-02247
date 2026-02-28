package com.oa.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("JWT工具类测试")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("生成Token")
    void testGenerateToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("验证有效Token")
    void testValidateValidToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    @DisplayName("验证无效Token")
    void testValidateInvalidToken() {
        assertFalse(jwtUtil.validateToken("invalid-token"));
    }

    @Test
    @DisplayName("验证空Token")
    void testValidateEmptyToken() {
        assertFalse(jwtUtil.validateToken(""));
    }

    @Test
    @DisplayName("验证null Token")
    void testValidateNullToken() {
        assertFalse(jwtUtil.validateToken(null));
    }

    @Test
    @DisplayName("从Token获取用户ID")
    void testGetUserId() {
        Long userId = 123L;
        String token = jwtUtil.generateToken(userId, "testuser");
        assertEquals(userId, jwtUtil.getUserId(token));
    }

    @Test
    @DisplayName("从Token获取用户名")
    void testGetUsername() {
        String username = "testuser";
        String token = jwtUtil.generateToken(1L, username);
        assertEquals(username, jwtUtil.getUsername(token));
    }
}
