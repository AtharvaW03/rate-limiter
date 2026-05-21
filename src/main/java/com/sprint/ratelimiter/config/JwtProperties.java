package com.sprint.ratelimiter.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    //Path to RSA public key (PEM, PKCS#8/SPKI format). Used to verify token signatures
    @NotNull
    private Resource publicKey;

    //Custom claim name carrying the user's tier
    @NotBlank
    private String tierClaim = "tier";
}