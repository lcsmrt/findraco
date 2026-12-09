package com.lcs.account.password.service;

import com.lcs.account.logout.service.LogoutService;
import com.lcs.account.oauth.service.RegisteredClients;
import com.lcs.account.password.exception.PasswordExceptions;
import com.lcs.account.password.model.MailLanguage;
import com.lcs.account.password.repository.PasswordResetTokenRepository;
import com.lcs.account.password.request.ResetPasswordRequest;
import com.lcs.account.shared.config.AppProperties;
import com.lcs.account.shared.ratelimit.RateLimit;
import com.lcs.account.shared.ratelimit.RateLimiter;
import com.lcs.account.shared.security.BrowserSessions;
import com.lcs.account.shared.security.EmailNormalizer;
import com.lcs.account.shared.security.OpaqueTokens;
import com.lcs.account.user.model.User;
import com.lcs.account.user.service.UserService;
import java.time.Clock;
import java.time.Duration;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class PasswordResetService {

    public static final Duration TOKEN_TTL = Duration.ofMinutes(60);

    private final PasswordResetTokenRepository tokens;
    private final UserService users;
    private final EmailService emailService;
    private final BrowserSessions browserSessions;
    private final LogoutService logoutService;
    private final RegisteredClients clients;
    private final Clock clock;
    private final RateLimiter rateLimiter;
    private final AppProperties appProperties;

    public PasswordResetService(
            PasswordResetTokenRepository tokens,
            UserService users,
            EmailService emailService,
            BrowserSessions browserSessions,
            LogoutService logoutService,
            RegisteredClients clients,
            Clock clock,
            RateLimiter rateLimiter,
            AppProperties appProperties) {
        this.tokens = tokens;
        this.users = users;
        this.emailService = emailService;
        this.browserSessions = browserSessions;
        this.logoutService = logoutService;
        this.clients = clients;
        this.clock = clock;
        this.rateLimiter = rateLimiter;
        this.appProperties = appProperties;
    }

    /**
     * Mails a reset link for the account, if one exists, pointing to the account's reset page. Unknown e-mails are a
     * silent no-op so the answer never reveals whether an account exists. Older links of the account stop working.
     * Limited per e-mail (no inbox bombing) and per client address. The mail is queued and the call returns at once.
     */
    @Transactional
    public void requestReset(String email, @Nullable String language, @Nullable String clientId, String ip) {
        rateLimiter.consume(RateLimit.FORGOT_IP, ip);
        rateLimiter.consume(RateLimit.FORGOT_EMAIL, EmailNormalizer.normalize(email));
        users.findByEmail(email).ifPresent(user -> {
            tokens.deleteAllByUser(user.id());
            String token = OpaqueTokens.generate();
            tokens.insert(user.id(), OpaqueTokens.hash(token), clock.instant().plus(TOKEN_TTL));
            emailService.sendPasswordResetEmail(
                    user.email(), resetUrl(token, clientId), MailLanguage.fromTag(language));
        });
    }

    /** Checks a link without consuming it. */
    @Transactional(readOnly = true)
    public boolean isTokenValid(String token) {
        return tokens.findUserOfValidToken(OpaqueTokens.hash(token), clock.instant())
                .isPresent();
    }

    /**
     * Sets the new password, consumes the link (single use) and signs the user out everywhere, apps and connectors
     * included; the browser that reset it is then signed in with the new password.
     */
    @Transactional
    public Authentication resetPassword(ResetPasswordRequest dto) {
        long userId = tokens.findUserOfValidToken(OpaqueTokens.hash(dto.token()), clock.instant())
                .orElseThrow(PasswordExceptions.InvalidPasswordResetTokenException::new);
        User user = users.findById(userId).orElseThrow(PasswordExceptions.InvalidPasswordResetTokenException::new);
        users.changePassword(userId, dto.password());
        tokens.deleteAllByUser(userId);
        browserSessions.endAll(user.subject());
        logoutService.endEveryGrant(user.subject());
        return BrowserSessions.passwordSignIn(user.subject());
    }

    /** The account's reset page; it names the app the user came from, when it is one of ours. */
    private String resetUrl(String token, @Nullable String clientId) {
        UriComponentsBuilder url = UriComponentsBuilder.fromUri(appProperties.url())
                .replacePath("/reset-password")
                .replaceQuery(null)
                .queryParam("token", token);
        if (clientId != null && clients.firstParty(clientId).isPresent()) {
            url.queryParam("client_id", clientId);
        }
        return url.build().toUriString();
    }
}
