package com.lcs.bff;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2RefreshTokenGrantRequest;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;

/**
 * Refreshes a session's account tokens once, however many of its requests cross the expiry together: the first one
 * asks the account and the others wait for its answer, keyed by the access token being replaced. A request that
 * loaded the session before the first one saved it still holds the old token, so a settled answer is kept for {@link
 * #REMEMBER} and handed to it too. An answer that could not be had ({@link RefreshOutcome#KEPT}) is not kept: the
 * next request asks again.
 */
class AccountTokenRefresher {

    static final Duration REMEMBER = Duration.ofMinutes(1);

    /** The outcome, and on {@code REFRESHED} the new tokens and the new ID token when the account sent one. */
    record Result(
            RefreshOutcome outcome,
            @Nullable OAuth2AuthorizedClient client,
            @Nullable String idToken) {}

    private final OAuth2AccessTokenResponseClient<OAuth2RefreshTokenGrantRequest> tokens;
    private final Cache<String, CompletableFuture<Result>> inFlight =
            Caffeine.newBuilder().expireAfterWrite(REMEMBER).build();

    AccountTokenRefresher(OAuth2AccessTokenResponseClient<OAuth2RefreshTokenGrantRequest> tokens) {
        this.tokens = tokens;
    }

    Result refresh(OAuth2AuthorizedClient client) {
        String key = client.getAccessToken().getTokenValue();
        CompletableFuture<Result> mine = new CompletableFuture<>();
        CompletableFuture<Result> shared = inFlight.asMap().putIfAbsent(key, mine);
        if (shared != null) {
            return shared.join();
        }
        Result result = ask(client);
        mine.complete(result);
        if (result.outcome() == RefreshOutcome.KEPT) {
            inFlight.asMap().remove(key, mine);
        }
        return result;
    }

    private Result ask(OAuth2AuthorizedClient client) {
        OAuth2RefreshToken refreshToken = client.getRefreshToken();
        if (refreshToken == null) {
            return new Result(RefreshOutcome.KEPT, null, null);
        }
        OAuth2AccessTokenResponse response;
        try {
            response = tokens.getTokenResponse(new OAuth2RefreshTokenGrantRequest(
                    client.getClientRegistration(), client.getAccessToken(), refreshToken));
        } catch (RuntimeException failure) {
            return new Result(RefreshOutcome.ofFailure(failure), null, null);
        }
        OAuth2RefreshToken next = response.getRefreshToken() != null ? response.getRefreshToken() : refreshToken;
        OAuth2AuthorizedClient refreshed = new OAuth2AuthorizedClient(
                client.getClientRegistration(), client.getPrincipalName(), response.getAccessToken(), next);
        Object idToken = response.getAdditionalParameters().get(OidcParameterNames.ID_TOKEN);
        return new Result(RefreshOutcome.REFRESHED, refreshed, idToken == null ? null : idToken.toString());
    }
}
