package com.lcs.account.shared.security;

import com.lcs.account.shared.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * The account sessions of browsers: opening one when a user signs in, and ending a user's sessions. A session's
 * principal name is the user id, so every session of a user is found by it.
 */
@Component
public class BrowserSessions {

    /** The only request a sign-in returns to: the authorization request that sent the browser to the sign-in page. */
    private static final String AUTHORIZE = "/oauth2/authorize";

    private final FindByIndexNameSessionRepository<? extends Session> sessions;
    private final HttpSessionSecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();
    private final HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
    private final CsrfAuthenticationStrategy csrfRotation;
    private final AppProperties appProperties;

    public BrowserSessions(
            FindByIndexNameSessionRepository<? extends Session> sessions,
            CsrfTokenRepository csrfTokens,
            AppProperties appProperties) {
        this.sessions = sessions;
        this.csrfRotation = new CsrfAuthenticationStrategy(csrfTokens);
        this.appProperties = appProperties;
    }

    /** The signed-in principal of a user who proved their password: the user id, and when they proved it. */
    public static Authentication passwordSignIn(String subject) {
        List<GrantedAuthority> factors =
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY));
        return UsernamePasswordAuthenticationToken.authenticated(subject, null, factors);
    }

    /**
     * Signs this browser in: a new session id (no fixation), the principal saved in it, a new CSRF token. Answers the
     * authorization request the browser was on its way to, on the account's origin, if there was one.
     */
    public Optional<String> open(Authentication signedIn, HttpServletRequest request, HttpServletResponse response) {
        HttpSession existing = request.getSession(false);
        if (existing == null) {
            request.getSession(true);
        } else {
            request.changeSessionId();
        }
        SecurityContext context = new SecurityContextImpl(signedIn);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        csrfRotation.onAuthentication(signedIn, request, response);
        return pendingAuthorization(request, response);
    }

    /** The id of this browser's session, if it has one. */
    public Optional<String> currentSessionId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return Optional.ofNullable(session).map(HttpSession::getId);
    }

    /** Ends this browser's session. */
    public void close(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    /** Ends every session of the user but {@code keptSessionId} (none when null). */
    public void endOthers(String subject, String keptSessionId) {
        sessions.findByPrincipalName(subject).keySet().stream()
                .filter(id -> !id.equals(keptSessionId))
                .forEach(sessions::deleteById);
    }

    /** Ends every session of the user. */
    public void endAll(String subject) {
        sessions.findByPrincipalName(subject).keySet().forEach(sessions::deleteById);
    }

    private Optional<String> pendingAuthorization(HttpServletRequest request, HttpServletResponse response) {
        SavedRequest saved = requestCache.getRequest(request, response);
        if (saved == null) {
            return Optional.empty();
        }
        requestCache.removeRequest(request, response);
        UriComponents target =
                UriComponentsBuilder.fromUriString(saved.getRedirectUrl()).build();
        if (!AUTHORIZE.equals(target.getPath())) {
            return Optional.empty();
        }
        // On the account's own origin: the saved URL was built from the request, which behind a TLS-terminating
        // proxy names the proxy's hop.
        return Optional.of(UriComponentsBuilder.fromUri(appProperties.url())
                .replacePath(target.getPath())
                .replaceQuery(target.getQuery())
                .build(true)
                .toUriString());
    }
}
