package com.lcs.bff;

import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;

/**
 * What a refresh of the account's tokens means for the app session: the account answered with new tokens, it said
 * the grant is gone ({@code invalid_grant}: a sign-out elsewhere, a password change), or it could not be asked (down,
 * a network failure, a 5xx) - and then the session goes on, since the account being away is no reason to sign out.
 */
public enum RefreshOutcome {
    REFRESHED,
    ENDED,
    KEPT;

    public static RefreshOutcome ofFailure(Throwable failure) {
        return failure instanceof OAuth2AuthorizationException oauth
                        && OAuth2ErrorCodes.INVALID_GRANT.equals(
                                oauth.getError().getErrorCode())
                ? ENDED
                : KEPT;
    }
}
