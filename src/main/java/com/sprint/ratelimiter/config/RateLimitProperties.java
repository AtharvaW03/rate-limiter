package com.sprint.ratelimiter.config;

import com.sprint.ratelimiter.tier.Tier;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.EnumMap;
import java.util.Map;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "ratelimit")
public class RateLimitProperties {
    @NotNull
    private Map<Tier, @Valid TierLimit> tiers = new EnumMap<>(Tier.class);

    @NotNull
    private FailureMode failureMode = FailureMode.ALLOW;

    @Getter
    @Setter
    public static class TierLimit{
        // Max tokens the bucket can hold
        @Positive
        private int capacity;

        // Tokens added per second
        @Positive
        private double refillRate;
    }

    public enum FailureMode{
        ALLOW, DENY
    }
}
