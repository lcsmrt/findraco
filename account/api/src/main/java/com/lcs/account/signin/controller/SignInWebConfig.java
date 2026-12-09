package com.lcs.account.signin.controller;

import com.lcs.account.shared.security.PublicEndpoints;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
public class SignInWebConfig {

    @Bean
    public PublicEndpoints sessionPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.GET, List.of(SignInRoutes.SESSION));
    }

    /** Public, but not unprotected: both carry the session's CSRF token. */
    @Bean
    public PublicEndpoints signInPublicEndpoints() {
        return new PublicEndpoints(HttpMethod.POST, List.of(SignInRoutes.SIGN_IN, SignInRoutes.SIGN_UP));
    }
}
