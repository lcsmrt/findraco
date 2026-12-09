package com.lcs.account.shared.security;

import com.lcs.account.shared.error.ProblemAccessDeniedHandler;
import com.lcs.account.shared.error.ProblemAuthenticationEntryPoint;
import com.lcs.account.shared.error.ProblemErrorController;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

/**
 * The account API's chain, and the catch-all: every path is authenticated unless public, and an unauthenticated call
 * answers a 401 problem, never a redirect. The account session authenticates it, so every state change, signing in
 * included, carries the CSRF token kept in that session (never a cookie a sibling subdomain could plant).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public SecurityFilterChain apiChain(
            HttpSecurity http,
            ProblemAuthenticationEntryPoint authenticationEntryPoint,
            ProblemAccessDeniedHandler accessDeniedHandler,
            CsrfTokenRepository csrfTokenRepository,
            List<PublicEndpoints> featurePublicEndpoints) {
        return http.authorizeHttpRequests(request -> {
                    featurePublicEndpoints.forEach(endpoints -> request.requestMatchers(
                                    endpoints.method(), endpoints.patterns().toArray(String[]::new))
                            .permitAll());
                    request.requestMatchers(
                                    "/swagger-ui/**",
                                    "/swagger-ui.html",
                                    "/v3/api-docs/**",
                                    // The error page renders a failure that happened outside a controller; behind
                                    // authentication it would turn into a 401.
                                    ProblemErrorController.PATH)
                            .permitAll()
                            .anyRequest()
                            .authenticated();
                })
                .csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository)
                        // An error dispatch keeps the failed request's method; the error page changes nothing.
                        .ignoringRequestMatchers(ProblemErrorController.PATH))
                // The API answers; it never sends the browser anywhere, so it saves no request to return to and
                // has no logout page of Spring's.
                .requestCache(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .headers(
                        headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives("frame-ancestors 'none'")))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .build();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    /** Password sign-in; an older hash is re-hashed with the current encoder on the next successful sign-in. */
    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            UserDetailsPasswordService userDetailsPasswordService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setUserDetailsPasswordService(userDetailsPasswordService);
        return provider;
    }
}
