package com.lcs.account.oauth;

import static com.lcs.account.support.ConnectorFlow.CLIENT_ID;
import static com.lcs.account.support.ConnectorFlow.LOOPBACK_CLIENT_ID;
import static com.lcs.account.support.ConnectorFlow.REDIRECT_URI;
import static com.lcs.account.support.ConnectorFlow.SCOPE;
import static com.lcs.account.support.ConnectorFlow.STATE;
import static com.lcs.account.support.ConnectorFlow.authorizeParams;
import static com.lcs.account.support.ConnectorFlow.authorizeRequest;
import static com.lcs.account.support.ConnectorFlow.claims;
import static com.lcs.account.support.ConnectorFlow.json;
import static com.lcs.account.support.ConnectorFlow.queryParam;
import static com.lcs.account.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Browser;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;

/** Claude's connectors: allowlisted Client ID Metadata Documents only, consent, PKCE, audience-bound tokens. */
class CimdClientIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    private ConnectorFlow flow;

    @BeforeEach
    void flow() {
        flow = new ConnectorFlow(mockMvc, accounts);
    }

    @Test
    void onlyAllowlistedMetadataDocumentsRegister() throws Exception {
        // No dynamic registration, under either of its usual paths.
        for (String registration : List.of("/oauth2/register", "/connect/register")) {
            mockMvc.perform(post(registration)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"redirect_uris\": [\"https://attacker.example/callback\"]}"))
                    .andExpect(status().isNotFound());
        }
        mockMvc.perform(get("/.well-known/oauth-authorization-server"))
                .andExpect(jsonPath("$.client_id_metadata_document_supported").value(true))
                .andExpect(jsonPath("$.registration_endpoint").doesNotExist());

        // A client id outside the allowlist is refused without a redirect, signed in or not.
        MultiValueMap<String, String> unlisted = authorizeParams();
        unlisted.set("client_id", "https://evil.example/oauth/client");
        Browser browser = flow.signIn(accounts.aUser());
        browser.perform(authorizeRequest(unlisted))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason(containsString("invalid_client")))
                .andExpect(redirectedUrl(null));

        // An allowlisted document registers its client: the request reaches the consent page.
        String consent = browser.perform(authorizeRequest())
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        assertThat(consent).startsWith("http://localhost/consent?");
        assertThat(queryParam(consent, "client_id")).isEqualTo(CLIENT_ID);
    }

    @Test
    void metadataAdvertisesBothClientKinds() throws Exception {
        for (String document :
                List.of("/.well-known/oauth-authorization-server", "/.well-known/openid-configuration")) {
            mockMvc.perform(get(document))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.issuer").value("http://localhost"))
                    .andExpect(jsonPath("$.authorization_endpoint").value("http://localhost/oauth2/authorize"))
                    .andExpect(jsonPath("$.token_endpoint").value("http://localhost/oauth2/token"))
                    .andExpect(jsonPath("$.code_challenge_methods_supported", hasItems("S256")))
                    .andExpect(jsonPath(
                            "$.token_endpoint_auth_methods_supported", hasItems("client_secret_basic", "none")))
                    .andExpect(jsonPath("$.grant_types_supported", hasItems("authorization_code", "refresh_token")))
                    .andExpect(jsonPath("$.scopes_supported", hasItems("openid", SCOPE, "daruma.read")))
                    .andExpect(jsonPath("$.introspection_endpoint").doesNotExist());
        }
        mockMvc.perform(get("/.well-known/openid-configuration"))
                .andExpect(jsonPath("$.end_session_endpoint").value("http://localhost/connect/logout"));
    }

    @Test
    void anonymousAuthorizeRedirectsToSignInNamingTheClient() throws Exception {
        String signIn = mockMvc.perform(authorizeRequest())
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(signIn).startsWith("http://localhost/sign-in?");
        assertThat(queryParam(signIn, "client_id")).isEqualTo(CLIENT_ID);
    }

    @Test
    void forwardedHttpsRedirectsStayOnTheIssuer() throws Exception {
        String signIn = mockMvc.perform(authorizeRequest()
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Port", "443")
                        .header("Host", "account.example"))
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        // The issuer is http://localhost in tests; a redirect built from the request would be https://account.example.
        assertThat(signIn).startsWith("http://localhost/sign-in?");
    }

    @Test
    void loopbackRedirectAnyPort() throws Exception {
        Browser browser = flow.signIn(accounts.aUser());

        // The registered http://localhost/callback is met on whatever port the client's listener got (RFC 8252).
        MultiValueMap<String, String> anyPort = authorizeParams();
        anyPort.set("client_id", LOOPBACK_CLIENT_ID);
        anyPort.set("redirect_uri", "http://localhost:54321/callback");
        String consent = browser.perform(authorizeRequest(anyPort))
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        String callback = browser.perform(post("/oauth2/authorize")
                        .param("client_id", LOOPBACK_CLIENT_ID)
                        .param("state", queryParam(consent, "state"))
                        .param("scope", SCOPE)
                        .param("consent_action", "allow"))
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        assertThat(callback).startsWith("http://localhost:54321/callback?");
        assertThat(queryParam(callback, "code")).isNotBlank();

        // Anything else than the port differing is not the registered URI: a 400 page, never a redirect.
        for (String refused : List.of(
                "http://localhost:1/other",
                "https://localhost:1/callback",
                "http://user@localhost:1/callback",
                "http://localhost.evil.example:1/callback")) {
            MultiValueMap<String, String> params = authorizeParams();
            params.set("client_id", LOOPBACK_CLIENT_ID);
            params.set("redirect_uri", refused);
            browser.perform(authorizeRequest(params))
                    .andExpect(status().isBadRequest())
                    .andExpect(redirectedUrl(null));
        }
    }

    @Test
    void signedInAuthorizeRedirectsToConsent() throws Exception {
        Browser browser = flow.signIn(accounts.aUser());

        String consent = browser.perform(authorizeRequest())
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(consent).startsWith("http://localhost/consent?");
        assertThat(queryParam(consent, "client_id")).isEqualTo(CLIENT_ID);
        assertThat(queryParam(consent, "scope")).isEqualTo(SCOPE);
        assertThat(queryParam(consent, "state")).isNotBlank().isNotEqualTo(STATE);
    }

    @Test
    void clientNamesTheConnectorAndTheRequestedRedirectHost() throws Exception {
        mockMvc.perform(get("/api/account/client").param("client_id", CLIENT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Client"))
                .andExpect(jsonPath("$.redirectHost").value("client.example"))
                .andExpect(jsonPath("$.homeUri").doesNotExist());
        mockMvc.perform(get("/api/account/client").param("client_id", "https://evil.example/oauth/client"))
                .andExpect(problem(HttpStatus.NOT_FOUND, "not-found"));

        Browser browser = flow.signIn(accounts.aUser());
        MultiValueMap<String, String> params = authorizeParams();
        params.set("client_id", LOOPBACK_CLIENT_ID);
        params.set("redirect_uri", "http://localhost:54321/callback");
        String consent = browser.perform(authorizeRequest(params))
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        // The client registers 127.0.0.1 and localhost; the consent names the one this request redirects to.
        mockMvc.perform(get("/api/account/client")
                        .param("client_id", LOOPBACK_CLIENT_ID)
                        .param("state", queryParam(consent, "state")))
                .andExpect(jsonPath("$.redirectHost").value("localhost"));
        // With no pending request, or one that is not this client's, it falls back to a registered host.
        mockMvc.perform(get("/api/account/client")
                        .param("client_id", LOOPBACK_CLIENT_ID)
                        .param("state", "unknown"))
                .andExpect(jsonPath("$.redirectHost").value("127.0.0.1"));
        mockMvc.perform(get("/api/account/client")
                        .param("client_id", CLIENT_ID)
                        .param("state", queryParam(consent, "state")))
                .andExpect(jsonPath("$.redirectHost").value("client.example"));
    }

    @Test
    void allowIssuesASingleUseCodeGoodForSixtySeconds() throws Exception {
        Browser browser = flow.signIn(accounts.aUser());

        String callback = flow.decide(browser, flow.consentState(browser), "allow")
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(callback).startsWith(REDIRECT_URI + "?");
        assertThat(queryParam(callback, "state")).isEqualTo(STATE);
        String code = queryParam(callback, "code");
        Double lifetime = jdbc.queryForObject(
                "SELECT EXTRACT(EPOCH FROM (authorization_code_expires_at - authorization_code_issued_at)) "
                        + "FROM oauth2_authorization WHERE authorization_code_value = ?",
                Double.class,
                code);
        assertThat(lifetime).isEqualTo(60.0);
        flow.exchange(code).andExpect(status().isOk());
        flow.exchange(code)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));

        String late = flow.code(accounts.aUser());
        jdbc.update(
                "UPDATE oauth2_authorization SET authorization_code_issued_at = now() - interval '61 seconds', "
                        + "authorization_code_expires_at = now() - interval '1 second' "
                        + "WHERE authorization_code_value = ?",
                late);
        flow.exchange(late)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
    }

    @Test
    void denyReturnsAccessDenied() throws Exception {
        Browser browser = flow.signIn(accounts.aUser());

        String callback = flow.decide(browser, flow.consentState(browser), "deny")
                .andExpect(status().isFound())
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(callback).startsWith(REDIRECT_URI + "?");
        var params = UriComponentsBuilder.fromUriString(callback).build().getQueryParams();
        assertThat(params.getFirst("error")).isEqualTo("access_denied");
        assertThat(params.getFirst("state")).isEqualTo(STATE);
        assertThat(params).doesNotContainKey("code");
    }

    @Test
    void missingPkceRefused() throws Exception {
        MultiValueMap<String, String> withoutChallenge = authorizeParams();
        withoutChallenge.remove("code_challenge");
        withoutChallenge.remove("code_challenge_method");
        MultiValueMap<String, String> plainChallenge = authorizeParams();
        plainChallenge.set("code_challenge_method", "plain");

        for (MultiValueMap<String, String> params : List.of(withoutChallenge, plainChallenge)) {
            String callback = mockMvc.perform(authorizeRequest(params))
                    .andExpect(status().isFound())
                    .andReturn()
                    .getResponse()
                    .getRedirectedUrl();

            assertThat(callback).startsWith(REDIRECT_URI + "?");
            assertThat(queryParam(callback, "error")).isEqualTo("invalid_request");
        }
    }

    @Test
    void codeExchangeIssuesAudienceBoundTokens() throws Exception {
        User user = accounts.aUser();

        JsonNode tokens = json(flow.exchange(flow.code(user)).andExpect(status().isOk()));

        assertThat(tokens.path("token_type").asString()).isEqualTo("Bearer");
        assertThat(tokens.path("refresh_token").asString()).isNotBlank();
        JsonNode access = claims(tokens.path("access_token").asString());
        assertThat(ConnectorFlow.audience(access)).isEqualTo(ConnectorFlow.RESOURCE);
        assertThat(access.path("iss").asString()).isEqualTo("http://localhost");
        assertThat(access.path("sub").asString()).isEqualTo(user.subject());
        assertThat(access.path("scope").toString()).contains(SCOPE);
        assertThat(access.path("exp").asLong() - access.path("iat").asLong()).isEqualTo(15 * 60);
    }
}
