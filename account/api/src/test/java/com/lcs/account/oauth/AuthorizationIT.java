package com.lcs.account.oauth;

import static com.lcs.account.support.ConnectorFlow.claims;
import static com.lcs.account.support.ConnectorFlow.json;
import static com.lcs.account.support.ConnectorFlow.queryParam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Accounts;
import com.lcs.account.support.AppFlow;
import com.lcs.account.support.Browser;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.sql.Timestamp;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;

/** The first-party apps: confidential clients, exact redirect URIs, no consent, one refresh token per grant. */
class AuthorizationIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void unregisteredRedirectUriIsRefusedWithoutRedirect() throws Exception {
        AppFlow findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        Browser browser = accounts.signedIn(accounts.aUser());

        for (String unregistered : List.of(
                "https://evil.example/login/oauth2/code/account",
                "http://findraco.localhost/login/oauth2/code/account/../../steal",
                "http://findraco.localhost/login/oauth2/code/accountx",
                // Another app's registered URI is not this app's.
                AppFlow.redirectUri(AppFlow.DARUMA))) {
            MultiValueMap<String, String> params = findraco.authorizeParams();
            params.set("redirect_uri", unregistered);

            browser.perform(get("/oauth2/authorize").queryParams(params))
                    .andExpect(status().isBadRequest())
                    .andExpect(redirectedUrl(null));
        }
    }

    @Test
    void aLiveAccountSessionSignsTheAppInWithoutAPrompt() throws Exception {
        AppFlow daruma = new AppFlow(mockMvc, AppFlow.DARUMA);
        Browser browser = accounts.signedIn(accounts.aUser());

        String callback = browser.perform(daruma.authorizeRequest())
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        // Straight back to the app with a code: no sign-in page, no consent page.
        assertThat(callback).startsWith(daruma.redirectUri() + "?");
        assertThat(queryParam(callback, "state")).isEqualTo(AppFlow.STATE);
        assertThat(queryParam(callback, "code")).isNotBlank();
    }

    @Test
    void anAppSignInWithoutASessionGoesToTheSignInPageNamingTheApp() throws Exception {
        String signIn = mockMvc.perform(new AppFlow(mockMvc, AppFlow.DARUMA).authorizeRequest())
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(signIn).isEqualTo("http://localhost/sign-in?client_id=daruma");
        mockMvc.perform(get("/api/account/client").param("client_id", "daruma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Daruma"))
                .andExpect(jsonPath("$.homeUri").value("http://daruma.localhost/"));
    }

    @Test
    void idTokenNamesTheAccountSessionAndTheUser() throws Exception {
        AppFlow findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        User user = accounts.aUser();
        Browser browser = accounts.signedIn(user);

        JsonNode tokens = json(findraco.exchange(findraco.code(browser)).andExpect(status().isOk()));

        JsonNode id = claims(tokens.path("id_token").asString());
        assertThat(id.path("sub").asString()).isEqualTo(user.subject());
        assertThat(ConnectorFlow.audience(id)).isEqualTo(AppFlow.FINDRACO);
        assertThat(id.path("nonce").asString()).isEqualTo(AppFlow.NONCE);
        assertThat(id.path("sid").asString()).isEqualTo(Accounts.sid(Accounts.sessionId(browser)));
        assertThat(id.path("email").asString()).isEqualTo(user.email());
        assertThat(id.path("name").asString()).isEqualTo(user.name());
        // The app's access token is for the app itself, never for an MCP resource, and lives 15 minutes.
        JsonNode access = claims(tokens.path("access_token").asString());
        assertThat(ConnectorFlow.audience(access)).isEqualTo(AppFlow.FINDRACO);
        assertThat(access.path("exp").asLong() - access.path("iat").asLong()).isEqualTo(15 * 60);
        Timestamp issuedAt =
                jdbc.queryForObject("SELECT refresh_token_issued_at FROM oauth2_authorization", Timestamp.class);
        Timestamp expiresAt =
                jdbc.queryForObject("SELECT refresh_token_expires_at FROM oauth2_authorization", Timestamp.class);
        assertThat(Duration.between(issuedAt.toInstant(), expiresAt.toInstant()))
                .isEqualTo(Duration.ofDays(30));
    }

    @Test
    void concurrentRefreshesWithOneTokenBothSucceed() throws Exception {
        AppFlow findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        String refreshToken = findraco.signIn(accounts.signedIn(accounts.aUser()))
                .path("refresh_token")
                .asString();

        List<Callable<JsonNode>> refreshes = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            refreshes.add(() -> json(findraco.refresh(refreshToken)));
        }
        List<JsonNode> answers = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(refreshes.size())) {
            for (Future<JsonNode> answer : pool.invokeAll(refreshes)) {
                answers.add(answer.get());
            }
        }

        // Every request got a new access token and the same refresh token back; the grant is alive afterwards.
        assertThat(answers).allSatisfy(answer -> {
            assertThat(answer.path("access_token").asString()).isNotBlank();
            assertThat(answer.path("refresh_token").asString()).isEqualTo(refreshToken);
        });
        findraco.refresh(refreshToken).andExpect(status().isOk());
    }

    @Test
    void refreshTokenOfAnotherClientIsRefused() throws Exception {
        AppFlow findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        AppFlow daruma = new AppFlow(mockMvc, AppFlow.DARUMA);
        String findracoRefreshToken = findraco.signIn(accounts.signedIn(accounts.aUser()))
                .path("refresh_token")
                .asString();

        daruma.refresh(findracoRefreshToken)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
        // The token still works for the app it was issued to.
        findraco.refresh(findracoRefreshToken).andExpect(status().isOk());
    }
}
