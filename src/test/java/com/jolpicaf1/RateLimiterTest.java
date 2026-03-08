package com.jolpicaf1;

import com.jolpicaf1.ratelimit.JolpicaRateLimiter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterTest {

    @Test
    void burstLimitDelaysFifthCall() {
        // 4 req/s burst limit
        JolpicaRateLimiter limiter = new JolpicaRateLimiter(4, 500);

        long start = System.nanoTime();
        for (int i = 0; i < 4; i++) {
            limiter.acquire();
        }
        long afterBurst = System.nanoTime();

        // First 4 calls should be nearly instant (< 200ms total)
        long burstMs = (afterBurst - start) / 1_000_000;
        assertThat(burstMs).isLessThan(200);

        // 5th call should be delayed
        limiter.acquire();
        long afterFifth = System.nanoTime();
        long fifthMs = (afterFifth - afterBurst) / 1_000_000;
        // Should be delayed at least ~200ms to wait for token refill
        assertThat(fifthMs).isGreaterThan(100);
    }

    @Test
    void acquireAsyncCompletes() throws Exception {
        JolpicaRateLimiter limiter = new JolpicaRateLimiter(4, 500);
        limiter.acquireAsync().get();
        // Should complete without exception
    }

    @Test
    void defaultConstructorWorks() {
        JolpicaRateLimiter limiter = new JolpicaRateLimiter();
        limiter.acquire(); // Should not throw
    }
}
