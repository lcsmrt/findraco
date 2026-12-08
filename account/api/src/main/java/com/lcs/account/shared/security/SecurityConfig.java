package com.lcs.account.shared.security;

import com.lcs.account.shared.error.ProblemAccessDeniedHandler;
import com.lcs.account.shared.error.ProblemAuthenticationEntryPoint;
import com.lcs.account.shared.error.ProblemErrorController;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The account API's chain, and the catch-all: every path is authenticated unless public, and an unauthenticated
 * call answers a 401 problem, never a redirect.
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
                // An error dispatch keeps the failed request's method; the error page changes nothing.
                .csrf(csrf -> csrf.ignoringRequestMatchers(ProblemErrorController.PATH))
                .headers(
                        headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives("frame-ancestors 'none'")))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .build();
    }
}
