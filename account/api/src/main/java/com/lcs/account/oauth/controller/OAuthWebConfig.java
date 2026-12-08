package com.lcs.account.oauth.controller;

import com.lcs.account.shared.security.PublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class OAuthWebConfig {

    /** The sign-in and consent pages name the client before anyone is signed in. */
    @Bean
    public PublicEndpoints oauthPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.GET, List.of(ClientRoutes.CLIENT));
    }
}
