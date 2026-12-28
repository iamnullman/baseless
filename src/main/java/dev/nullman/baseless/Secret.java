package dev.nullman.baseless;

import java.security.SecureRandom;

/** SipHash-2-4 with a key nobody sees: what it returns says nothing about what went in. */
public final class Secret {

    private final long key0;
    private final long key1;

    Secret(long key0, long key1) {
        this.key0 = key0;
        this.key1 = key1;
    }

    static Secret create() {
        SecureRandom random = new SecureRandom();
        return new Secret(random.nextLong(), random.nextLong());
    }

    long mix(long first, long second) {
        long v0 = key0 ^ 0x736f6d6570736575L;
        long v1 = key1 ^ 0x646f72616e646f6dL;
        long v2 = key0 ^ 0x6c7967656e657261L;
        long v3 = key1 ^ 0x7465646279746573L;
        long word = first;
        // Two words, their length in bytes, then the four closing rounds.
        for (int step = 0; step < 4; step++) {
            if (step == 1) {
                word = second;
            } else if (step == 2) {
                word = 16L << 56;
            } else if (step == 3) {
                word = 0;
                v2 ^= 0xff;
            }
            v3 ^= word;
            for (int round = step == 3 ? 4 : 2; round > 0; round--) {
                v0 += v1;
                v2 += v3;
                v1 = Long.rotateLeft(v1, 13) ^ v0;
                v3 = Long.rotateLeft(v3, 16) ^ v2;
                v0 = Long.rotateLeft(v0, 32);
                v2 += v1;
                v0 += v3;
                v1 = Long.rotateLeft(v1, 17) ^ v2;
                v3 = Long.rotateLeft(v3, 21) ^ v0;
                v2 = Long.rotateLeft(v2, 32);
            }
            v0 ^= word;
        }
        return v0 ^ v1 ^ v2 ^ v3;
    }
}
