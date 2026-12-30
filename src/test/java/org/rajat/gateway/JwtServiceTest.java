package org.rajat.gateway;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwt = new JwtService("a".repeat(32), 30);

    @Test
    void readsBackUsername() {
        assertEquals("rajat", jwt.readUsername(jwt.createToken("rajat")));
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        String forged = new JwtService("b".repeat(32), 30).createToken("rajat");
        assertThrows(JwtException.class, () -> jwt.readUsername(forged));
    }
}
