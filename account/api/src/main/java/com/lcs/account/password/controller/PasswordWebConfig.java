package com.lcs.account.password.controller;

import com.lcs.account.shared.security.PublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class PasswordWebConfig {

    @Bean
    public PublicEndpoints passwordResetPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.POST, List.of(PasswordRoutes.FORGOT, PasswordRoutes.RESET));
    }

    @Bean
    public PublicEndpoints passwordResetValidationPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.GET, List.of(PasswordRoutes.RESET_VALIDATE));
    }
}
