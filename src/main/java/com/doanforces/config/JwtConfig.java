package com.doanforces.config;

import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.util.ObjectUtils;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {

    @Value("${spring.jwt.secret}")
    private String secret;
    private NimbusJwtDecoder jwtDecoder;

    @Bean
    public SecretKey getSecretKey() {

        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HS256");
    }

    @Bean
    public JwtEncoder jwtEncoder() {

        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    @Bean
    public JwtDecoder jwtDecoder() {

        return token -> {
            
            if (ObjectUtils.isEmpty(jwtDecoder)) {
                jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey())
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

            }

            return jwtDecoder.decode(token);
        };
    }

}
