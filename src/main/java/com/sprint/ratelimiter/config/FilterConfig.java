package com.sprint.ratelimiter.config;

import com.sprint.ratelimiter.ratelimit.RateLimitFilter;
import com.sprint.ratelimiter.ratelimit.RateLimiter;
import com.sprint.ratelimiter.tier.TierResolver;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class FilterConfig {

    @Bean
    RateLimitFilter rateLimitFilter(TierResolver tierResolver, RateLimiter rateLimiter) {
        return new RateLimitFilter(tierResolver, rateLimiter);
    }

    @Bean
    FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(RateLimitFilter filter) {
        FilterRegistrationBean<RateLimitFilter> reg = new FilterRegistrationBean<>(filter);
        reg.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        reg.addUrlPatterns("/api/*");
        return reg;
    }
}