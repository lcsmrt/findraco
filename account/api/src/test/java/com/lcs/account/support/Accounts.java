package com.lcs.account.support;

import com.lcs.account.user.model.User;
import com.lcs.account.user.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Users and their account sessions, made directly: a test of the authorization server starts signed in without going
 * through the sign-in endpoint, which has its own tests. Every user's password is {@link #PASSWORD}.
 */
@TestComponent
public class Accounts {

    public static final String PASSWORD = "password";

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final FindByIndexNameSessionRepository<? extends Session> sessions;
    private final MockMvc mockMvc;

    public Accounts(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            FindByIndexNameSessionRepository<? extends Session> sessions,
            MockMvc mockMvc) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.sessions = sessions;
        this.mockMvc = mockMvc;
    }

    public User aUser() {
        int n = SEQUENCE.incrementAndGet();
        return users.insert("user" + n + "@example.com", "User " + n, passwordEncoder.encode(PASSWORD), Instant.now());
    }

    /** A browser holding a live account session of the user, as a password sign-in leaves it. */
    public Browser signedIn(User user) {
        Browser browser = new Browser(mockMvc);
        browser.setCookie(Browser.SESSION_COOKIE, cookieValue(open(sessions, user)));
        return browser;
    }

    /** The session id a browser's session cookie carries (the cookie holds it Base64-encoded). */
    public static String sessionId(Browser browser) {
        String cookie = browser.cookie(Browser.SESSION_COOKIE);
        if (cookie == null) {
            throw new IllegalStateException("The browser holds no account session.");
        }
        return new String(Base64.getDecoder().decode(cookie), StandardCharsets.UTF_8);
    }

    /** The {@code sid} an ID token issued from this session carries: the SHA-256 of the session id, Base64url. */
    public static String sid(String sessionId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(sessionId.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public int sessionsOf(User user) {
        return sessions.findByPrincipalName(user.subject()).size();
    }

    private static <S extends Session> String open(FindByIndexNameSessionRepository<S> repository, User user) {
        S session = repository.createSession();
        UsernamePasswordAuthenticationToken signedIn = UsernamePasswordAuthenticationToken.authenticated(
                user.subject(),
                null,
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)));
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, new SecurityContextImpl(signedIn));
        repository.save(session);
        return session.getId();
    }

    private static String cookieValue(String sessionId) {
        return Base64.getEncoder().encodeToString(sessionId.getBytes(StandardCharsets.UTF_8));
    }
}
