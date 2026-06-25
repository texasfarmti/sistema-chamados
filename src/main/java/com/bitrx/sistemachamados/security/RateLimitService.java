package com.bitrx.sistemachamados.security;

import io.github.bucket4j.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket criarNovoBucket() {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1))))
                .build();
    }

    public Bucket resolveBucket(String ip) {
        return buckets.computeIfAbsent(ip, k -> criarNovoBucket());
    }

    public void reset(String ip) {
    buckets.remove(ip);
    }
}