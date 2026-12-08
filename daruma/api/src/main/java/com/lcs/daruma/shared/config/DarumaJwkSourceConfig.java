package com.lcs.daruma.shared.config;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.SecurityContext;
import java.net.MalformedURLException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The keys that verify access tokens: the issuer's public key set, fetched from {@code app.oauth.jwks-uri} on the
 * first token and cached after that, so the application starts while the issuer is down.
 */
@Configuration(proxyBeanMethods = false)
public class DarumaJwkSourceConfig {

    @Bean
    public JWKSource<SecurityContext> jwkSource(DarumaAuthProperties properties) throws MalformedURLException {
        return JWKSourceBuilder.create(properties.jwksUri().toURL()).build();
    }
}
