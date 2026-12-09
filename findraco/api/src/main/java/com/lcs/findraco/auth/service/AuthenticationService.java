package com.lcs.findraco.auth.service;

import com.lcs.findraco.auth.request.LoginRequest;
import com.lcs.findraco.auth.service.SessionService.IssuedSession;
import com.lcs.findraco.shared.ratelimit.RateLimit;
import com.lcs.findraco.shared.ratelimit.RateLimiter;
import com.lcs.findraco.shared.security.EmailNormalizer;
import com.lcs.findraco.shared.security.PasswordNormalizer;
import com.lcs.findraco.user.model.User;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final DarumaSessionService darumaSessionService;
    private final RateLimiter rateLimiter;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            DarumaSessionService darumaSessionService,
            RateLimiter rateLimiter) {
        this.authenticationManager = authenticationManager;
        this.darumaSessionService = darumaSessionService;
        this.rateLimiter = rateLimiter;
    }

    /**
     * Checks the credentials and opens a session of the Daruma PWA, until Daruma signs in through the account.
     * Attempts are limited per client address and per e-mail, so a password cannot be guessed from many addresses
     * either.
     */
    @Transactional
    public IssuedSession authenticateForDaruma(LoginRequest dto, String ip) {
        return darumaSessionService.open(verified(dto, ip));
    }

    private User verified(LoginRequest dto, String ip) {
        rateLimiter.consume(RateLimit.LOGIN_IP, ip);
        rateLimiter.consume(RateLimit.LOGIN_EMAIL, EmailNormalizer.normalize(dto.email()));

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                EmailNormalizer.normalize(dto.email()), PasswordNormalizer.normalize(dto.password())));

        return ((CustomUserDetails) authentication.getPrincipal()).getUser();
    }
}
