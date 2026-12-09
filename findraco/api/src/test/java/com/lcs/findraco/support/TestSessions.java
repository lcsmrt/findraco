package com.lcs.findraco.support;

import com.lcs.bff.BffRoutes;
import com.lcs.findraco.user.model.User;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Signs a request in as a user, the way the web is signed in: an app session in the session store, as a sign-in
 * through the account leaves it (the account's {@code sub} is the user's id), sent in the session cookie with the
 * session's CSRF token. Every IT goes through {@link #asUser}; what the sign-in itself does (the account, the cookie's
 * attributes, the refresh) is proven by bff-session's tests and the end-to-end suite.
 */
@TestComponent
public class TestSessions {

    private static final String CSRF_ATTRIBUTE = HttpSessionCsrfTokenRepository.class.getName() + ".CSRF_TOKEN";
    private static final String CSRF_HEADER = "X-CSRF-TOKEN";
    private static final String COOKIE = new BffRoutes("findraco").cookie();

    @Autowired
    private SessionRepository<? extends Session> sessions;

    public RequestPostProcessor asUser(User user) {
        return request -> {
            String csrf = UUID.randomUUID().toString();
            String sessionId = open(sessions, user.getId(), csrf);
            List<Cookie> cookies =
                    new ArrayList<>(request.getCookies() == null ? List.of() : List.of(request.getCookies()));
            cookies.add(
                    new Cookie(COOKIE, Base64.getEncoder().encodeToString(sessionId.getBytes(StandardCharsets.UTF_8))));
            request.setCookies(cookies.toArray(Cookie[]::new));
            request.addHeader(CSRF_HEADER, csrf);
            return request;
        };
    }

    private static <S extends Session> String open(SessionRepository<S> repository, long userId, String csrf) {
        Instant now = Instant.now();
        OidcIdToken idToken = OidcIdToken.withTokenValue("test-id-token")
                .subject(String.valueOf(userId))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        List<GrantedAuthority> authorities = AuthorityUtils.createAuthorityList("OIDC_USER");
        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(
                new DefaultOidcUser(authorities, idToken), authorities, BffRoutes.REGISTRATION_ID);
        S session = repository.createSession();
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(authentication));
        session.setAttribute(CSRF_ATTRIBUTE, new DefaultCsrfToken(CSRF_HEADER, "_csrf", csrf));
        repository.save(session);
        return session.getId();
    }
}
