package com.lcs.account.logout.service;

import com.lcs.account.oauth.model.Grant;
import com.lcs.account.oauth.service.GrantService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Signing out, like Google: an account session ends together with every app session opened from it. The grants end
 * first, then each app hears it over the back channel, so an app that misses the message still finds its grant gone.
 */
@Service
public class LogoutService {

    private final GrantService grants;
    private final BackChannelLogoutSender backChannel;

    public LogoutService(GrantService grants, BackChannelLogoutSender backChannel) {
        this.grants = grants;
        this.backChannel = backChannel;
    }

    /** Ends the apps signed in from the account session {@code sid} of the user. */
    public void endAppsOfSession(String subject, String sid) {
        List<Grant> ended = grants.revokeSession(subject, sid);
        backChannel.notify(ended);
    }

    /** Ends every grant of the user, apps and connectors, and tells the apps. */
    public void endEveryGrant(String subject) {
        List<Grant> ended = grants.revokeAll(subject);
        backChannel.notify(ended);
    }

    /** The {@code sid} the ID tokens of a session carry: the SHA-256 of its id, Base64url, as Spring's provider sets it. */
    public static String sidOf(String sessionId) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(sessionId.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is part of every Java runtime.", exception);
        }
    }
}
