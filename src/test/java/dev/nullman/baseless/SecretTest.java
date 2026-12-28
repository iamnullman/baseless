package dev.nullman.baseless;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class SecretTest {

    @Test
    void isSipHash() {
        // From the reference implementation: key 00..0f, message 00..0f.
        Secret secret = new Secret(0x0706050403020100L, 0x0f0e0d0c0b0a0908L);
        assertEquals(0x3f2acc7f57c29bdbL, secret.mix(0x0706050403020100L, 0x0f0e0d0c0b0a0908L));
    }

    @Test
    void isNewEveryTime() {
        assertNotEquals(Secret.create().mix(1, 1), Secret.create().mix(1, 1));
    }
}
