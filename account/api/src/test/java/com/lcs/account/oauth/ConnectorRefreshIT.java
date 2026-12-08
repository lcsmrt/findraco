package com.lcs.account.oauth;

import static com.lcs.account.support.ConnectorFlow.CLIENT_ID;
import static com.lcs.account.support.ConnectorFlow.claims;
import static com.lcs.account.support.ConnectorFlow.json;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.sql.Timestamp;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;

/** A connector's refresh tokens rotate, expire after 30 idle days, and a replayed one revokes the grant. */
class ConnectorRefreshIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    private ConnectorFlow flow;

    @BeforeEach
    void flow() {
        flow = new ConnectorFlow(mockMvc, accounts);
    }

    @Test
    void refreshRotates() throws Exception {
        User user = accounts.aUser();
        String used = flow.connect(user).path("refresh_token").asString();

        JsonNode renewed = json(flow.refresh(used, CLIENT_ID).andExpect(status().isOk()));

        String next = renewed.path("refresh_token").asString();
        assertThat(next).isNotBlank().isNotEqualTo(used);
        JsonNode access = claims(renewed.path("access_token").asString());
        assertThat(access.path("sub").asString()).isEqualTo(user.subject());
        assertThat(access.path("aud").toString()).contains(ConnectorFlow.RESOURCE);
        flow.refresh(used, CLIENT_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
    }

    @Test
    void idleRefreshExpires() throws Exception {
        String refreshToken =
                flow.connect(accounts.aUser()).path("refresh_token").asString();
        Timestamp issuedAt =
                jdbc.queryForObject("SELECT refresh_token_issued_at FROM oauth2_authorization", Timestamp.class);
        Timestamp expiresAt =
                jdbc.queryForObject("SELECT refresh_token_expires_at FROM oauth2_authorization", Timestamp.class);
        assertThat(Duration.between(issuedAt.toInstant(), expiresAt.toInstant()))
                .isEqualTo(Duration.ofDays(30));

        // Thirty days without a refresh: the token's own expiry has passed.
        jdbc.update("UPDATE oauth2_authorization SET refresh_token_issued_at = now() - interval '30 days 1 second', "
                + "refresh_token_expires_at = now() - interval '1 second'");

        flow.refresh(refreshToken, CLIENT_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
    }

    @Test
    void replayRevokesGrant() throws Exception {
        User user = accounts.aUser();
        String first = flow.connect(user).path("refresh_token").asString();
        String second = json(flow.refresh(first, CLIENT_ID).andExpect(status().isOk()))
                .path("refresh_token")
                .asString();

        flow.refresh(first, CLIENT_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));

        flow.refresh(second, CLIENT_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
        assertThat(grantsOf(user)).isZero();
    }

    @Test
    void unlistedClientCannotRefresh() throws Exception {
        String refreshToken =
                flow.connect(accounts.aUser()).path("refresh_token").asString();

        flow.refresh(refreshToken, "https://evil.example/oauth/client")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("invalid_client"));
    }

    private int grantsOf(User user) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM oauth2_authorization WHERE principal_name = ?", Integer.class, user.subject());
        return count == null ? 0 : count;
    }
}
