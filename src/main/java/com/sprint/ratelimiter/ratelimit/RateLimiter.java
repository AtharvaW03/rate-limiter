package com.sprint.ratelimiter.ratelimit;

import com.sprint.ratelimiter.tier.Tier;

public interface RateLimiter {
    RateLimitResult tryConsume(String key, Tier tier);
}