package com.retail.gateway;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import org.springframework.cloud.gateway.filter.ratelimit.AbstractRateLimiter;
import org.springframework.cloud.gateway.filter.ratelimit.RateLimiter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
public class RateLimitConfig implements RateLimiter {

    private final Map<String, Bucket> buckets = new HashMap<>();

    @Override
    public Mono<Response> isAllowed(String routeId, String id) {
        return Mono.just(isAllowedRequest(routeId, id));
    }

    private Response isAllowedRequest(String routeId, String id) {
        String key = routeId + ":" + id;
        Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket());
        return bucket.tryConsume(1) ? new Response(true, new HashMap<>()) : new Response(false, new HashMap<>());
    }

    private Bucket createBucket() {
        Bandwidth limit = Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1)));
        return Bucket4j.builder().addLimit(limit).build();
    }
}