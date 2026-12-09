package com.lcs.account.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.lcs.account.user.model.User;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Drives the authorization server as Claude and the user's browser do: authorize, consent, exchange the code, refresh.
 * The connector is the test client pinned in {@code src/test/resources/oauth/cimd/}; the PKCE pair is RFC 7636's
 * example.
 */
public final class ConnectorFlow {

    public static final String CLIENT_ID = "http://127.0.0.1:1/oauth/test-client";
    public static final String LOOPBACK_CLIENT_ID = "http://127.0.0.1:1/oauth/loopback-client";
    public static final String REDIRECT_URI = "https://client.example/callback";
    public static final String RESOURCE = "http://localhost/mcp";
    public static final String SCOPE = "findraco.mcp";
    public static final String STATE = "client-state";
    public static final String CODE_VERIFIER = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";
    public static final String CODE_CHALLENGE = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final MockMvc mockMvc;
    private final Accounts accounts;
    private final @Nullable String resource;
    private final String scope;

    /** A connector of findraco's MCP resource. */
    public ConnectorFlow(MockMvc mockMvc, Accounts accounts) {
        this(mockMvc, accounts, RESOURCE, SCOPE);
    }

    /** A connector of another resource (none when null), asking for the given space-separated scopes. */
    public ConnectorFlow(MockMvc mockMvc, Accounts accounts, @Nullable String resource, String scope) {
        this.mockMvc = mockMvc;
        this.accounts = accounts;
        this.resource = resource;
        this.scope = scope;
    }

    public static MultiValueMap<String, String> authorizeParams() {
        return authorizeParams(RESOURCE, SCOPE);
    }

    /** The parameters of the authorization request Claude opens in the browser. */
    public static MultiValueMap<String, String> authorizeParams(@Nullable String resource, String scope) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("response_type", "code");
        params.add("client_id", CLIENT_ID);
        params.add("redirect_uri", REDIRECT_URI);
        params.add("scope", scope);
        params.add("state", STATE);
        params.add("code_challenge", CODE_CHALLENGE);
        params.add("code_challenge_method", "S256");
        if (resource != null) {
            params.add("resource", resource);
        }
        return params;
    }

    public static MockHttpServletRequestBuilder authorizeRequest(MultiValueMap<String, String> params) {
        return get("/oauth2/authorize").queryParams(params);
    }

    public static MockHttpServletRequestBuilder authorizeRequest() {
        return authorizeRequest(authorizeParams());
    }

    /** A browser signed in at the account as the user. */
    public Browser signIn(User user) {
        return accounts.signedIn(user);
    }

    /** The {@code state} the consent page posts back, from the redirect to it. */
    public String consentState(Browser browser) throws Exception {
        String consent = browser.perform(authorizeRequest(authorizeParams(resource, scope)))
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        return queryParam(Objects.requireNonNull(consent, "the redirect to the consent page"), "state");
    }

    /** The consent form's post, as the consent page sends it for "Allow" or "Deny". */
    public ResultActions decide(Browser browser, String state, String action) throws Exception {
        return browser.perform(post("/oauth2/authorize")
                .param("client_id", CLIENT_ID)
                .param("state", state)
                .param("scope", scope.split(" "))
                .param("consent_action", action));
    }

    /** A code issued to the connector after the user, signed in, allows. */
    public String code(User user) throws Exception {
        Browser browser = signIn(user);
        String callback = decide(browser, consentState(browser), "allow")
                .andReturn()
                .getResponse()
                .getRedirectedUrl();
        return queryParam(Objects.requireNonNull(callback, "the redirect to the client"), "code");
    }

    public ResultActions exchange(String code) throws Exception {
        return exchange(code, resource);
    }

    /** The token request names {@code requestedResource} (none when null), whatever the authorization request named. */
    public ResultActions exchange(String code, @Nullable String requestedResource) throws Exception {
        return mockMvc.perform(withResource(
                post("/oauth2/token")
                        .param("grant_type", "authorization_code")
                        .param("code", code)
                        .param("redirect_uri", REDIRECT_URI)
                        .param("client_id", CLIENT_ID)
                        .param("code_verifier", CODE_VERIFIER),
                requestedResource));
    }

    public ResultActions refresh(String refreshToken, String clientId) throws Exception {
        return refresh(refreshToken, clientId, resource);
    }

    public ResultActions refresh(String refreshToken, String clientId, @Nullable String requestedResource)
            throws Exception {
        return mockMvc.perform(withResource(
                post("/oauth2/token")
                        .param("grant_type", "refresh_token")
                        .param("refresh_token", refreshToken)
                        .param("client_id", clientId),
                requestedResource));
    }

    private static MockHttpServletRequestBuilder withResource(
            MockHttpServletRequestBuilder request, @Nullable String requestedResource) {
        return requestedResource == null ? request : request.param("resource", requestedResource);
    }

    /** The token response of a full connection: sign in, allow, exchange. */
    public JsonNode connect(User user) throws Exception {
        return json(exchange(code(user)));
    }

    public static JsonNode json(ResultActions result) throws Exception {
        return JSON.readTree(result.andReturn().getResponse().getContentAsString());
    }

    /** The claims of a JWT, read without checking its signature. */
    public static JsonNode claims(String jwt) {
        int start = jwt.indexOf('.') + 1;
        String payload = jwt.substring(start, jwt.indexOf('.', start));
        return JSON.readTree(new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8));
    }

    /** The single audience of a token's claims, which JSON writes as a string or a one-element array. */
    public static String audience(JsonNode claims) {
        JsonNode aud = claims.path("aud");
        return aud.isArray() ? aud.get(0).asString() : aud.asString();
    }

    /** A query parameter of a redirect, decoded as the browser decodes it. */
    public static String queryParam(String url, String name) {
        String value =
                UriComponentsBuilder.fromUriString(url).build().getQueryParams().getFirst(name);
        return UriUtils.decode(Objects.requireNonNull(value, name), StandardCharsets.UTF_8);
    }
}
