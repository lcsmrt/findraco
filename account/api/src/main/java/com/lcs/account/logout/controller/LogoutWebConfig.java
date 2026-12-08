package com.lcs.account.logout.controller;

import com.lcs.account.shared.security.PublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class LogoutWebConfig {

    /** A page left open after the session ended still signs out cleanly; the CSRF token still guards it. */
    @Bean
    public PublicEndpoints signOutPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.POST, List.of(LogoutRoutes.SIGN_OUT));
    }
}
