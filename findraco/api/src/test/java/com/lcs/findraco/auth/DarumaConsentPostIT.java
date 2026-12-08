package com.lcs.findraco.auth;

import static com.lcs.findraco.support.OAuthClientFlow.CLIENT_ID;
import static com.lcs.findraco.support.OAuthClientFlow.claims;
import static com.lcs.findraco.support.OAuthClientFlow.json;
import static com.lcs.findraco.support.OAuthClientFlow.queryParam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.OAuthClientFlow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;

/**
 * The consent form's post for Daruma's two scopes, written out field by field as the page sends it: {@code client_id},
 * {@code state}, one {@code scope} field per scope and {@code consent_action}. The server reads each value of
 * {@code scope} as a whole scope, so the two scopes folded into one space-separated value are not a grant: that was
 * the bug that kept Claude looping on the consent page.
 */
class DarumaConsentPostIT extends AbstractIntegrationTest {

    private static final String DARUMA_RESOURCE = "http://daruma.localhost/mcp";

    private OAuthClientFlow flow;

    @BeforeEach
    void flow() {
        flow = new OAuthClientFlow(mockMvc, DARUMA_RESOURCE, "daruma.read daruma.write");
    }

    private ResultActions postConsent(MockHttpSession session, String state, String... scopeFields) throws Exception {
        return mockMvc.perform(post("/oauth2/authorize")
                .session(session)
                .param("client_id", CLIENT_ID)
                .param("state", state)
                .param("scope", scopeFields)
                .param("consent_action", "allow"));
    }

    @Test
    void consentPostedAsTheFormDoesYieldsACodeAndADarumaToken() throws Exception {
        MockHttpSession session = flow.signIn(fixtures.aUser());
        String state = flow.consentState(session);

        String callback = postConsent(session, state, "daruma.read", "daruma.write")
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(callback).startsWith(OAuthClientFlow.REDIRECT_URI + "?");
        String code = queryParam(callback, "code");
        assertThat(code).isNotBlank();
        JsonNode tokens = json(flow.exchange(code));
        JsonNode claims = claims(tokens.path("access_token").asString());
        assertThat(
                        claims.path("aud").isArray()
                                ? claims.path("aud").get(0).asString()
                                : claims.path("aud").asString())
                .isEqualTo(DARUMA_RESOURCE);
        assertThat(claims.path("scope").valueStream().map(JsonNode::asString))
                .containsExactlyInAnyOrder("daruma.read", "daruma.write");
    }

    @Test
    void bothScopesFoldedIntoOneFieldAreNotAGrant() throws Exception {
        MockHttpSession session = flow.signIn(fixtures.aUser());
        String state = flow.consentState(session);

        String callback = postConsent(session, state, "daruma.read daruma.write")
                .andReturn()
                .getResponse()
                .getRedirectedUrl();

        assertThat(callback == null || !callback.contains("code=")).isTrue();
    }
}
