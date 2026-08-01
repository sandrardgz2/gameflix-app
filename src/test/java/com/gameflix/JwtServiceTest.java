package com.gameflix;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    // Must be at least 32 characters for HS256.
    private static final String SECRET = "test-secret-key-that-is-long-enough-1234567890";
    private static final long ONE_HOUR = 3_600_000L;

    private final JwtService jwtService = new JwtService(SECRET, ONE_HOUR);

    @Test
    void generatedToken_ShouldContainUsernameAndRole() {
        User user = new User("alice", "hashed", Role.ADMIN);

        String token = jwtService.generateToken(user);

        Assertions.assertEquals("alice", jwtService.extractUsername(token));
        Assertions.assertEquals("ADMIN", jwtService.parseClaims(token).get("role", String.class));
    }

    @Test
    void extractUsername_ShouldReturnNull_ForTamperedToken() {
        User user = new User("alice", "hashed");
        String token = jwtService.generateToken(user);

        String tampered = token.substring(0, token.length() - 4) + "aaaa";

        Assertions.assertNull(jwtService.extractUsername(tampered));
    }

    @Test
    void extractUsername_ShouldReturnNull_ForTokenSignedWithADifferentSecret() {
        JwtService attacker = new JwtService("a-totally-different-secret-key-0987654321", ONE_HOUR);
        String forged = attacker.generateToken(new User("mallory", "hashed", Role.ADMIN));

        Assertions.assertNull(jwtService.extractUsername(forged));
    }

    @Test
    void extractUsername_ShouldReturnNull_ForExpiredToken() {
        // Negative lifetime means the token is already expired when created.
        JwtService expiring = new JwtService(SECRET, -1000L);
        String expired = expiring.generateToken(new User("bob", "hashed"));

        Assertions.assertNull(jwtService.extractUsername(expired));
    }

    @Test
    void extractUsername_ShouldReturnNull_ForGarbageInput() {
        Assertions.assertNull(jwtService.extractUsername("not-a-jwt"));
    }
}
