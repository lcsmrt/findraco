package com.lcs.daruma.mcp.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.lcs.daruma.mcp.config.DarumaMcpProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.TimeMeter;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/** One token bucket per player in memory (one application instance), over the injected clock. */
@Component
public class DarumaRateLimiter {

    private static final long MAX_PLAYERS = 10_000;

    private final DarumaMcpProperties properties;
    private final TimeMeter timeMeter;
    private final Cache<String, Bucket> buckets;

    public DarumaRateLimiter(DarumaMcpProperties properties, Clock clock) {
        this.properties = properties;
        this.timeMeter = new ClockTimeMeter(clock);
        this.buckets = Caffeine.newBuilder()
                .maximumSize(MAX_PLAYERS)
                .expireAfterAccess(properties.rateLimitPeriod())
                .build();
    }

    /** Takes one call from the player's bucket; false when it is empty. */
    public boolean tryConsume(String player) {
        return buckets.get(player, ignored -> newBucket()).tryConsume(1);
    }

    private Bucket newBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(properties.rateLimitCapacity())
                        .refillIntervally(properties.rateLimitCapacity(), properties.rateLimitPeriod())
                        .build())
                .withCustomTimePrecision(timeMeter)
                .build();
    }

    private record ClockTimeMeter(Clock clock) implements TimeMeter {

        @Override
        public long currentTimeNanos() {
            return ChronoUnit.NANOS.between(Instant.EPOCH, clock.instant());
        }

        @Override
        public boolean isWallClockBased() {
            return true;
        }
    }
}
