package com.lcs.bff;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.web.util.UriUtils;

/**
 * {@code POST /api/<app>/sign-out}: the app session ends here, then the browser goes to the account's RP-initiated
 * logout, which ends the account session and every app session opened from it, and shows the account's signed-out
 * page. The ID token hint is read before the session ends ({@link #logoutHandler()} runs first).
 */
class SignOutHandler implements LogoutSuccessHandler {

    private static final String ID_TOKEN = SignOutHandler.class.getName() + ".ID_TOKEN";

    private final String accountLogout;
    private final String clientId;

    SignOutHandler(String accountLogout, String clientId) {
        this.accountLogout = accountLogout;
        this.clientId = clientId;
    }

    LogoutHandler logoutHandler() {
        return (request, response, authentication) -> {
            String idToken = AccountSessions.idToken(request.getSession(false));
            if (idToken != null) {
                request.setAttribute(ID_TOKEN, idToken);
            }
        };
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        response.setHeader("Cache-Control", "no-store");
        if (!(request.getAttribute(ID_TOKEN) instanceof String idToken)) {
            response.sendRedirect(ReturnPath.HOME);
            return;
        }
        response.sendRedirect(accountLogout
                + "?id_token_hint=" + UriUtils.encodeQueryParam(idToken, StandardCharsets.UTF_8)
                + "&client_id=" + UriUtils.encodeQueryParam(clientId, StandardCharsets.UTF_8));
    }
}
