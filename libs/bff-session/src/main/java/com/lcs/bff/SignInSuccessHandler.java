package com.lcs.bff;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * The session is open: it keeps the account session id ({@code sid}) the back-channel logout will name and the ID
 * token the sign-out will hand back, then sends the user to the path they started from.
 */
class SignInSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        HttpSession session = request.getSession();
        if (authentication.getPrincipal() instanceof OidcUser user) {
            AccountSessions.remember(session, user.getIdToken());
        }
        Object returnPath = session.getAttribute(SignInFilter.RETURN_PATH);
        session.removeAttribute(SignInFilter.RETURN_PATH);
        response.sendRedirect(returnPath instanceof String path ? ReturnPath.of(path) : ReturnPath.HOME);
    }
}
