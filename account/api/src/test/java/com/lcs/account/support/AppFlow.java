package com.lcs.account.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;

/**
 * Drives the provider as a first-party app's backend does (the BFF): sends the browser to authorize, exchanges the code
 * with its client secret, refreshes. The clients and secrets are those of {@code application-test.properties}.
 */
public final class AppFlow {

    public static final String FINDRACO = "findraco";
    public static final String DARUMA = "daruma";
    public static final String SCOPE = "openid profile email";
    public static final String STATE = "app-state";
    public static final String NONCE = "app-nonce";

    private final MockMvc mockMvc;
    private final String clientId;

    public AppFlow(MockMvc mockMvc, String clientId) {
        this.mockMvc = mockMvc;
        this.clientId = clientId;
    }

    public String clientId() {
        return clientId;
    }

    public String redirectUri() {
        return redirectUri(clientId);
    }

    public static String redirectUri(String clientId) {
        return "http://" + clientId + ".localhost/login/oauth2/code/account";
    }

    public static String secret(String clientId) {
        return FINDRACO.equals(clientId)
                ? "findraco-test-secret-findraco-test-secret"
                : "daruma-test-secret-daruma-test-secret-daruma";
    }

    public MultiValueMap<String, String> authorizeParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("response_type", "code");
        params.add("client_id", clientId);
        params.add("redirect_uri", redirectUri());
        params.add("scope", SCOPE);
        params.add("state", STATE);
        params.add("nonce", NONCE);
        params.add("code_challenge", ConnectorFlow.CODE_CHALLENGE);
        params.add("code_challenge_method", "S256");
        return params;
    }

    public MockHttpServletRequestBuilder authorizeRequest() {
        return get("/oauth2/authorize").queryParams(authorizeParams());
    }

    /** The code the browser brings back to the app, signed in at the account. */
    public String code(Browser browser) throws Exception {
        String callback =
                browser.perform(authorizeRequest()).andReturn().getResponse().getRedirectedUrl();
        return ConnectorFlow.queryParam(Objects.requireNonNull(callback, "the redirect to the app"), "code");
    }

    public ResultActions exchange(String code) throws Exception {
        return mockMvc.perform(authenticated(post("/oauth2/token")
                .param("grant_type", "authorization_code")
                .param("code", code)
                .param("redirect_uri", redirectUri())
                .param("code_verifier", ConnectorFlow.CODE_VERIFIER)));
    }

    public ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(authenticated(
                post("/oauth2/token").param("grant_type", "refresh_token").param("refresh_token", refreshToken)));
    }

    /** Signed in at the account, authorized and exchanged: the app's token response. */
    public JsonNode signIn(Browser browser) throws Exception {
        return ConnectorFlow.json(exchange(code(browser)));
    }

    private MockHttpServletRequestBuilder authenticated(MockHttpServletRequestBuilder request) {
        String credentials = HttpHeaders.encodeBasicAuth(clientId, secret(clientId), StandardCharsets.UTF_8);
        return request.header(HttpHeaders.AUTHORIZATION, "Basic " + credentials);
    }
}
