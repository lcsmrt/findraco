package com.lcs.findraco.auth.config;

import com.lcs.bff.BffSession;
import com.lcs.findraco.auth.controller.AuthRoutes;
import com.lcs.findraco.shared.error.ProblemAccessDeniedHandler;
import com.lcs.findraco.shared.error.ProblemAuthenticationEntryPoint;
import com.lcs.findraco.shared.error.ProblemErrorController;
import com.lcs.findraco.shared.security.AuthenticatedUser;
import com.lcs.findraco.shared.security.PublicEndpoints;
import com.lcs.findraco.shared.web.RequestHeaders;
import com.lcs.findraco.shared.web.RequestIdFilter;
import com.lcs.findraco.shared.web.RequestLogFilter;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final BffSession bffSession;
    private final ProblemAuthenticationEntryPoint authenticationEntryPoint;
    private final ProblemAccessDeniedHandler accessDeniedHandler;
    private final CorsProperties corsProperties;
    private final List<PublicEndpoints> featurePublicEndpoints;

    public SecurityConfig(
            BffSession bffSession,
            UserDetailsService userDetailsService,
            ProblemAuthenticationEntryPoint authenticationEntryPoint,
            ProblemAccessDeniedHandler accessDeniedHandler,
            CorsProperties corsProperties,
            List<PublicEndpoints> featurePublicEndpoints) {
        this.userDetailsService = userDetailsService;
        this.bffSession = bffSession;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.corsProperties = corsProperties;
        this.featurePublicEndpoints = List.copyOf(featurePublicEndpoints);
    }

    /**
     * The app's chain, and the catch-all: the authorization server's and the MCP endpoint's chains claim their own
     * paths first, and every other path, known or not, is the app's (authenticated unless public). The web is signed
     * in by the account's session ({@link BffSession}); a public route needs no session, so it needs no CSRF token.
     */
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        List<RequestMatcher> publicRoutes = Stream.concat(
                        featurePublicEndpoints.stream()
                                .flatMap(endpoints -> endpoints.patterns().stream()
                                        .map(pattern -> PathPatternRequestMatcher.withDefaults()
                                                .matcher(endpoints.method(), pattern))),
                        Stream.of(
                                        AuthRoutes.AUTH + "/login",
                                        AuthRoutes.AUTH + "/refresh",
                                        AuthRoutes.AUTH + "/logout",
                                        AuthRoutes.AUTH + "/forgot-password",
                                        AuthRoutes.AUTH + "/reset-password",
                                        AuthRoutes.AUTH + "/reset-password/validate")
                                .map(path ->
                                        PathPatternRequestMatcher.withDefaults().matcher(path)))
                .map(RequestMatcher.class::cast)
                .toList();

        return bffSession
                .configure(http)
                .csrf(csrf -> csrf.ignoringRequestMatchers(publicRoutes.toArray(RequestMatcher[]::new)))
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(request -> {
                    publicRoutes.forEach(route -> request.requestMatchers(route).permitAll());
                    request.requestMatchers(
                                    "/swagger-ui/**",
                                    "/swagger-ui.html",
                                    "/v3/api-docs/**",
                                    // The error page renders a failure that happened before or outside
                                    // a controller; behind authentication it would turn into a 401.
                                    ProblemErrorController.PATH)
                            .permitAll()
                            .anyRequest()
                            .authenticated();
                })
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // The request log names the session's user; the context is cleared before the log line is written.
                .addFilterBefore(
                        (request, response, chain) -> {
                            AuthenticatedUser.of(
                                            SecurityContextHolder.getContext().getAuthentication())
                                    .ifPresent(user ->
                                            request.setAttribute(RequestLogFilter.USER_ID_ATTRIBUTE, user.id()));
                            chain.doFilter(request, response);
                        },
                        AuthorizationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            PasswordEncoder passwordEncoder, UserDetailsPasswordService userDetailsPasswordService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        provider.setUserDetailsPasswordService(userDetailsPasswordService);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(corsProperties.allowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "X-CSRF-TOKEN", RequestIdFilter.HEADER, RequestHeaders.TIME_ZONE));
        config.setExposedHeaders(List.of(RequestIdFilter.HEADER));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
        src.registerCorsConfiguration("/**", config);
        return src;
    }
}
