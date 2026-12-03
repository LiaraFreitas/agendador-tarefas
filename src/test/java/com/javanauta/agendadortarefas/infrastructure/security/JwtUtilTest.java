package com.javanauta.agendadortarefas.infrastructure.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();
    private static final String SECRET_KEY = "c3VhLWNoYXZlLXNlY3JldGEtc3VwZXItc2VndXJhLXF1ZS1kZXZlLXNlci1iZW0tbG9uZ2E=";

    @Test
    void extractEmailShouldReturnTokenSubject() {
        String token = createToken("user@example.com", new Date(System.currentTimeMillis() + 60_000));

        assertThat(jwtUtil.extractEmailFromToken(token)).isEqualTo("user@example.com");
    }

    @Test
    void isTokenExpiredShouldReturnFalseForValidToken() {
        String token = createToken("user@example.com", new Date(System.currentTimeMillis() + 60_000));

        assertThat(jwtUtil.isTokenExpired(token)).isFalse();
    }

    @Test
    void isTokenExpiredShouldRejectExpiredToken() {
        String token = createToken("user@example.com", new Date(System.currentTimeMillis() - 60_000));

        assertThatThrownBy(() -> jwtUtil.isTokenExpired(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void validateTokenShouldMatchSubjectAndExpiration() {
        String token = createToken("user@example.com", new Date(System.currentTimeMillis() + 60_000));

        assertThat(jwtUtil.validateToken(token, "user@example.com")).isTrue();
        assertThat(jwtUtil.validateToken(token, "another@example.com")).isFalse();
    }

    @Test
    void extractEmailShouldRejectMalformedToken() {
        assertThatThrownBy(() -> jwtUtil.extractEmailFromToken("not-a-jwt"))
                .isInstanceOf(RuntimeException.class);
    }

    private String createToken(String subject, Date expiration) {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY));
        return Jwts.builder()
                .subject(subject)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }
}
