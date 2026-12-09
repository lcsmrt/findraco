package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.web.client.ResourceAccessException;

class RefreshOutcomeTest {

    @Test
    void onlyInvalidGrantEndsTheSession() {
        assertThat(RefreshOutcome.ofFailure(new OAuth2AuthorizationException(new OAuth2Error("invalid_grant"))))
                .isEqualTo(RefreshOutcome.ENDED);
    }

    @Test
    void networkAndServerFailuresKeepTheSession() {
        assertThat(RefreshOutcome.ofFailure(
                        new OAuth2AuthorizationException(new OAuth2Error("invalid_token_response"))))
                .isEqualTo(RefreshOutcome.KEPT);
        assertThat(RefreshOutcome.ofFailure(new OAuth2AuthorizationException(new OAuth2Error("invalid_client"))))
                .isEqualTo(RefreshOutcome.KEPT);
        assertThat(RefreshOutcome.ofFailure(new ResourceAccessException("connection refused")))
                .isEqualTo(RefreshOutcome.KEPT);
    }
}
