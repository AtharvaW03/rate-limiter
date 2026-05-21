package com.sprint.ratelimiter.ratelimit;

import com.sprint.ratelimiter.config.RateLimitProperties;
import com.sprint.ratelimiter.config.RateLimitProperties.FailureMode;
import com.sprint.ratelimiter.config.RateLimitProperties.TierLimit;
import com.sprint.ratelimiter.tier.Tier;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenBucketRateLimiter implements RateLimiter {

    private static final String KEY_PREFIX = "rl:";

    private final StringRedisTemplate redis;
    private final RateLimitProperties props;

    private DefaultRedisScript<List> script;

    @PostConstruct
    void loadScript() {
        DefaultRedisScript<List> s = new DefaultRedisScript<>();
        s.setScriptSource(new ResourceScriptSource(
                new ClassPathResource("scripts/token_bucket.lua")));
        s.setResultType(List.class);
        this.script = s;
        log.info("Loaded token bucket Lua script");
    }

    @Override
    public RateLimitResult tryConsume(String key, Tier tier) {
        TierLimit limit = props.getTiers().get(tier);
        if (limit == null) {
            throw new IllegalStateException("No rate limit configured for tier: " + tier);
        }

        String redisKey = KEY_PREFIX + key;
        long now = System.currentTimeMillis();

        try {
            @SuppressWarnings("unchecked")
            List<Long> result = redis.execute(
                    script,
                    List.of(redisKey),
                    String.valueOf(limit.getCapacity()),
                    String.valueOf(limit.getRefillRate()),
                    String.valueOf(now),
                    "1"
            );

            boolean allowed = result.get(0) == 1L;
            long remaining = result.get(1);
            long retryAfterMs = result.get(2);

            return allowed
                    ? RateLimitResult.allowed(remaining, limit.getCapacity())
                    : RateLimitResult.denied(remaining, limit.getCapacity(),
                    Duration.ofMillis(retryAfterMs));

        } catch (DataAccessException e) {
            return handleRedisFailure(e, limit);
        }
    }

    private RateLimitResult handleRedisFailure(DataAccessException e, TierLimit limit) {
        if (props.getFailureMode() == FailureMode.ALLOW) {
            log.warn("Redis failure, failing open: {}", e.getMessage());
            return RateLimitResult.allowed(limit.getCapacity(), limit.getCapacity());
        }
        log.warn("Redis failure, failing closed: {}", e.getMessage());
        return RateLimitResult.denied(0, limit.getCapacity(), Duration.ofSeconds(1));
    }
}