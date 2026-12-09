package com.lcs.bff;

import jakarta.servlet.http.HttpSession;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

/** What an app session keeps of the account's: its {@code sid} and the latest ID token. */
final class AccountSessions {

    static final String SID = AccountSessions.class.getName() + ".SID";
    static final String ID_TOKEN = AccountSessions.class.getName() + ".ID_TOKEN";

    private AccountSessions() {}

    static void remember(HttpSession session, OidcIdToken idToken) {
        Object sid = idToken.getClaims().get("sid");
        if (sid != null) {
            session.setAttribute(SID, sid.toString());
        }
        session.setAttribute(ID_TOKEN, idToken.getTokenValue());
    }

    static void rememberIdToken(HttpSession session, String idToken) {
        session.setAttribute(ID_TOKEN, idToken);
    }

    static @Nullable String idToken(@Nullable HttpSession session) {
        return session == null ? null : session.getAttribute(ID_TOKEN) instanceof String token ? token : null;
    }

    static @Nullable String sid(HttpSession session) {
        return session.getAttribute(SID) instanceof String sid ? sid : null;
    }
}
