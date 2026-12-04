package com.lcs.findraco.auth.controller;

import com.lcs.findraco.shared.security.PublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration(proxyBeanMethods = false)
public class AccountWebConfig {

    /** Signing in, renewing and signing out of Daruma happen before (or without) an access token. */
    @Bean
    public PublicEndpoints accountSessionPublicEndpoints() {
        return new PublicEndpoints(
                HttpMethod.POST,
                List.of(
                        AccountRoutes.DARUMA_SESSION + "/login",
                        AccountRoutes.DARUMA_SESSION + "/refresh",
                        AccountRoutes.DARUMA_SESSION + "/logout"));
    }
}
