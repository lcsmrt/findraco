package com.lcs.account.signin.service;

import com.lcs.account.shared.ratelimit.RateLimit;
import com.lcs.account.shared.ratelimit.RateLimiter;
import com.lcs.account.shared.security.BrowserSessions;
import com.lcs.account.shared.security.EmailNormalizer;
import com.lcs.account.shared.security.PasswordNormalizer;
import com.lcs.account.signin.request.SignInRequest;
import com.lcs.account.signin.request.SignUpRequest;
import com.lcs.account.signin.response.UserResponse;
import com.lcs.account.user.model.User;
import com.lcs.account.user.service.UserService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Who may open an account session: the right credentials, within the limits; or a new account. */
@Service
public class SignInService {

    private static final Logger log = LoggerFactory.getLogger(SignInService.class);

    private final AuthenticationProvider credentials;
    private final UserService users;
    private final RateLimiter rateLimiter;

    public SignInService(AuthenticationProvider credentials, UserService users, RateLimiter rateLimiter) {
        this.credentials = credentials;
        this.users = users;
        this.rateLimiter = rateLimiter;
    }

    /**
     * Checks the credentials, limited per client address and per e-mail so a password cannot be guessed from many
     * addresses either. A wrong password and an unknown e-mail fail alike.
     */
    @Transactional
    public Authentication authenticate(SignInRequest dto, String ip) {
        String email = EmailNormalizer.normalize(dto.email());
        rateLimiter.consume(RateLimit.LOGIN_IP, ip);
        rateLimiter.consume(RateLimit.LOGIN_EMAIL, email);
        try {
            Authentication verified = credentials.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                    email, PasswordNormalizer.normalize(dto.password())));
            return BrowserSessions.passwordSignIn(verified.getName());
        } catch (AuthenticationException failure) {
            log.info("Sign-in failed: {}", failure.getClass().getSimpleName());
            throw failure;
        }
    }

    /** Signs the visitor up with the sign-up rules findraco had (validation, unique e-mail, a limit per address). */
    @Transactional
    public Authentication register(SignUpRequest dto, String ip) {
        rateLimiter.consume(RateLimit.REGISTER_IP, ip);
        User user = users.register(dto.name(), dto.email(), dto.password());
        return BrowserSessions.passwordSignIn(user.subject());
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> user(long userId) {
        return users.findById(userId).map(UserResponse::from);
    }
}
