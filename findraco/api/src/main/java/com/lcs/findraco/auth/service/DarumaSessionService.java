package com.lcs.findraco.auth.service;

import com.lcs.findraco.auth.model.SessionAudience;
import com.lcs.findraco.auth.service.SessionService.AudienceSession;
import com.lcs.findraco.auth.service.SessionService.IssuedSession;
import com.lcs.findraco.user.model.User;
import org.springframework.stereotype.Service;

/**
 * The Daruma PWA's session: the same session rows as findraco's, of the {@code daruma} audience, with a Daruma access
 * token. A findraco session token never renews it and its token never renews a findraco session.
 */
@Service
public class DarumaSessionService {

    private final SessionService sessionService;
    private final DarumaAccessTokens accessTokens;

    public DarumaSessionService(SessionService sessionService, DarumaAccessTokens accessTokens) {
        this.sessionService = sessionService;
        this.accessTokens = accessTokens;
    }

    public IssuedSession open(User user) {
        return issued(sessionService.open(user, SessionAudience.DARUMA));
    }

    public IssuedSession rotate(String sessionToken) {
        return issued(sessionService.rotate(sessionToken, SessionAudience.DARUMA));
    }

    public void revoke(String sessionToken) {
        sessionService.revoke(sessionToken, SessionAudience.DARUMA);
    }

    private IssuedSession issued(AudienceSession session) {
        return new IssuedSession(accessTokens.issue(session.userId()), session.sessionToken());
    }
}
