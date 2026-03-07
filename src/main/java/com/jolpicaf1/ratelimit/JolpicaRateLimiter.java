package com.jolpicaf1.ratelimit;

import com.jolpicaf1.JolpicaConfig;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class JolpicaRateLimiter {

    private final Bucket burstBucket;
    private final Bucket sustainedBucket;

    public JolpicaRateLimiter() {
        this(JolpicaConfig.BURST_REQUESTS_PER_SECOND, JolpicaConfig.SUSTAINED_REQUESTS_PER_HOUR);
    }

    public JolpicaRateLimiter(int burstPerSec, int sustainedPerHour) {
        this.burstBucket = Bucket.builder()
            .addLimit(Bandwidth.builder()
                .capacity(burstPerSec)
                .refillGreedy(burstPerSec, Duration.ofSeconds(1))
                .build())
            .build();

        this.sustainedBucket = Bucket.builder()
            .addLimit(Bandwidth.builder()
                .capacity(sustainedPerHour)
                .refillGreedy(sustainedPerHour, Duration.ofHours(1))
                .build())
            .build();
    }

    public void acquire() {
        try {
            burstBucket.asBlocking().consume(1);
            sustainedBucket.asBlocking().consume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limiter interrupted", e);
        }
    }

    public CompletableFuture<Void> acquireAsync() {
        return CompletableFuture.runAsync(this::acquire);
    }
}
