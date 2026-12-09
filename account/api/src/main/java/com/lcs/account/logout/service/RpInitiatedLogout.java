package com.lcs.account.logout.service;

import com.lcs.account.oauth.service.OAuthClientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.server.authorization.oidc.authentication.OidcLogoutAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

/**
 * An app's "sign out" ({@code /connect/logout}, OpenID Connect RP-Initiated Logout, already checked by Spring: a valid
 * ID token hint, a registered post-logout URI). It ends the account session the ID token names and every app session
 * opened from it, then shows the account's signed-out page, or returns to the app's registered post-logout URI when
 * the app asked for it.
 */
@Component
public class RpInitiatedLogout implements AuthenticationSuccessHandler {

    public static final String SIGNED_OUT_PAGE = "/signed-out";

    private final LogoutService logoutService;
    private final OAuthClientService clients;
    private final SecurityContextLogoutHandler sessionLogout = new SecurityContextLogoutHandler();

    public RpInitiatedLogout(LogoutService logoutService, OAuthClientService clients) {
        this.logoutService = logoutService;
        this.clients = clients;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        OidcLogoutAuthenticationToken logout = (OidcLogoutAuthenticationToken) authentication;
        OidcIdToken idToken = logout.getIdToken();
        String sid = idToken.getClaimAsString("sid");
        if (sid != null) {
            logoutService.endAppsOfSession(idToken.getSubject(), sid);
        }
        if (logout.isPrincipalAuthenticated()) {
            sessionLogout.logout(request, response, (Authentication) logout.getPrincipal());
        }
        response.sendRedirect(redirect(logout));
    }

    private String redirect(OidcLogoutAuthenticationToken logout) {
        if (StringUtils.hasText(logout.getPostLogoutRedirectUri())) {
            UriComponentsBuilder back = UriComponentsBuilder.fromUriString(logout.getPostLogoutRedirectUri());
            if (StringUtils.hasText(logout.getState())) {
                back.queryParam("state", UriUtils.encode(logout.getState(), StandardCharsets.UTF_8));
            }
            return back.build(true).toUriString();
        }
        UriComponentsBuilder page = UriComponentsBuilder.fromUri(clients.issuer())
                .replacePath(SIGNED_OUT_PAGE)
                .replaceQuery(null);
        if (StringUtils.hasText(logout.getClientId())) {
            page.queryParam("client_id", UriUtils.encode(logout.getClientId(), StandardCharsets.UTF_8));
        }
        return page.build(true).toUriString();
    }
}
