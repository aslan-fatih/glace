package com.glace.backend.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String SECRET = "glace-super-secret-jwt-signing-key-must-be-at-least-512-bits-long-for-hs512-algorithm";
    private static final long EXPIRATION = 86_400_000L; // 24h

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", EXPIRATION);
    }

    @Test
    void generateToken_shouldReturnNonBlankToken() {
        String token = jwtService.generateToken("http://example.com", "user1", "pass1");
        assertThat(token).isNotBlank();
    }

    @Test
    void extractUsername_shouldReturnCorrectUsername() {
        String token = jwtService.generateToken("http://example.com", "user1", "pass1");
        assertThat(jwtService.extractUsername(token)).isEqualTo("user1");
    }

    @Test
    void extractCredentials_shouldReturnCorrectCredentials() {
        String token = jwtService.generateToken("http://example.com", "user1", "pass1");
        XtreamCredentials creds = jwtService.extractCredentials(token);
        assertThat(creds.host()).isEqualTo("http://example.com");
        assertThat(creds.username()).isEqualTo("user1");
        assertThat(creds.password()).isEqualTo("pass1");
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        String token = jwtService.generateToken("http://example.com", "user1", "pass1");
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L); // already expired
        String token = jwtService.generateToken("http://example.com", "user1", "pass1");
        assertThat(jwtService.isTokenValid(token)).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForGarbageToken() {
        assertThat(jwtService.isTokenValid("not.a.token")).isFalse();
    }

    @Test
    void getExpirationMs_shouldReturnConfiguredValue() {
        assertThat(jwtService.getExpirationMs()).isEqualTo(EXPIRATION);
    }
}
