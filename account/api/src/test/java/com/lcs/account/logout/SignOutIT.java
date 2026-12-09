package com.lcs.account.logout;

import static com.lcs.account.support.ConnectorFlow.claims;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Accounts;
import com.lcs.account.support.AppFlow;
import com.lcs.account.support.Browser;
import com.lcs.account.support.FakeBackChannel;
import com.lcs.account.user.model.User;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtTypeValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;

/**
 * Signing out, like Google: the account session ends with every app session opened from it, and each app hears it
 * over the back channel with a logout token naming the session.
 */
class SignOutIT extends AbstractIntegrationTest {

    private static final FakeBackChannel APPS = new FakeBackChannel();
    private static final String EVENT = "http://schemas.openid.net/event/backchannel-logout";

    @DynamicPropertySource
    static void backChannel(DynamicPropertyRegistry registry) {
        registry.add("app.oauth.clients.findraco.back-channel-logout-uri", () -> APPS.uri(AppFlow.FINDRACO));
        registry.add("app.oauth.clients.daruma.back-channel-logout-uri", () -> APPS.uri(AppFlow.DARUMA));
    }

    @Autowired
    private JdbcClient jdbc;

    private AppFlow findraco;
    private AppFlow daruma;

    @BeforeEach
    void apps() {
        APPS.clear();
        findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        daruma = new AppFlow(mockMvc, AppFlow.DARUMA);
    }

    @Test
    void accountSignOutEndsThisBrowserAndItsApps() throws Exception {
        User user = accounts.aUser();
        Browser here = accounts.signedIn(user);
        Browser elsewhere = accounts.signedIn(user);
        String findracoHere = findraco.signIn(here).path("refresh_token").asString();
        String darumaHere = daruma.signIn(here).path("refresh_token").asString();
        String findracoElsewhere =
                findraco.signIn(elsewhere).path("refresh_token").asString();
        String sid = Accounts.sid(Accounts.sessionId(here));

        here.postJson("/api/account/sign-out", Map.of()).andExpect(status().isNoContent());

        // This browser and both its apps are out; the user's other browser and its app are not.
        here.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
        findraco.refresh(findracoHere).andExpect(status().isBadRequest());
        daruma.refresh(darumaHere).andExpect(status().isBadRequest());
        elsewhere.perform(get("/api/account/me")).andExpect(status().isOk());
        findraco.refresh(findracoElsewhere).andExpect(status().isOk());
        // Each app got one valid logout token naming this session.
        assertThat(APPS.received())
                .extracting(FakeBackChannel.Received::app)
                .containsExactlyInAnyOrder(AppFlow.FINDRACO, AppFlow.DARUMA);
        for (FakeBackChannel.Received message : APPS.received()) {
            assertValidLogoutToken(message, user, sid);
        }
    }

    @Test
    void appSignOutEndsTheAccountSessionAndShowsTheSignedOutPage() throws Exception {
        User user = accounts.aUser();
        Browser browser = accounts.signedIn(user);
        JsonNode darumaTokens = daruma.signIn(browser);
        String findracoRefresh = findraco.signIn(browser).path("refresh_token").asString();
        String sid = Accounts.sid(Accounts.sessionId(browser));

        browser.perform(get("/connect/logout")
                        .queryParam(
                                "id_token_hint", darumaTokens.path("id_token").asString())
                        .queryParam("client_id", AppFlow.DARUMA))
                .andDo(result ->
                        System.out.println("DBG " + result.getResponse().getErrorMessage()))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("http://localhost/signed-out?client_id=daruma"));

        browser.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
        // findraco, signed in from the same account session, is out too, and was told so.
        findraco.refresh(findracoRefresh).andExpect(status().isBadRequest());
        assertThat(APPS.received())
                .extracting(FakeBackChannel.Received::app)
                .containsExactlyInAnyOrder(AppFlow.FINDRACO, AppFlow.DARUMA);
        assertValidLogoutToken(APPS.received().getFirst(), user, sid);
        assertThat(grantsOf(user)).isZero();
    }

    @Test
    void appSignOutReturnsOnlyToTheAppsRegisteredAddress() throws Exception {
        User user = accounts.aUser();
        Browser browser = accounts.signedIn(user);
        String idToken = daruma.signIn(browser).path("id_token").asString();

        browser.perform(get("/connect/logout")
                        .queryParam("id_token_hint", idToken)
                        .queryParam("post_logout_redirect_uri", "https://evil.example/")
                        .queryParam("state", "s"))
                .andExpect(status().isBadRequest())
                .andExpect(redirectedUrl(null));
        browser.perform(get("/api/account/me")).andExpect(status().isOk());

        browser.perform(get("/connect/logout")
                        .queryParam("id_token_hint", idToken)
                        .queryParam("post_logout_redirect_uri", "http://daruma.localhost/")
                        .queryParam("state", "s"))
                .andExpect(redirectedUrl("http://daruma.localhost/?state=s"));
        browser.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void aPasswordChangeTellsEveryAppOfTheUser() throws Exception {
        User user = accounts.aUser();
        Browser here = accounts.signedIn(user);
        Browser elsewhere = accounts.signedIn(user);
        findraco.signIn(here);
        daruma.signIn(elsewhere);

        here.postJson(
                        "/api/account/password",
                        Map.of("currentPassword", Accounts.PASSWORD, "newPassword", "a brand new password"))
                .andExpect(status().isNoContent());

        assertThat(APPS.received())
                .extracting(FakeBackChannel.Received::app)
                .containsExactlyInAnyOrder(AppFlow.FINDRACO, AppFlow.DARUMA);
    }

    private void assertValidLogoutToken(FakeBackChannel.Received message, User user, String sid) throws Exception {
        // Signed by the provider's published key, so the app can verify it.
        String jwks =
                mockMvc.perform(get("/oauth2/jwks")).andReturn().getResponse().getContentAsString();
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSource(new ImmutableJWKSet<>(JWKSet.parse(jwks)))
                .build();
        // As the apps' Spring Security reads it: a logout token is typed logout+jwt.
        decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(
                List.<OAuth2TokenValidator<Jwt>>of(new JwtTypeValidator("JWT", "logout+jwt"))));
        Jwt token = decoder.decode(message.logoutToken());

        assertThat(token.getHeaders()).containsEntry("typ", "logout+jwt");
        assertThat(token.getIssuer()).hasToString("http://localhost");
        assertThat(token.getAudience()).containsExactly(message.app());
        assertThat(token.getSubject()).isEqualTo(user.subject());
        assertThat(token.getClaimAsString("sid")).isEqualTo(sid);
        assertThat(token.getId()).isNotBlank();
        assertThat(token.getIssuedAt()).isNotNull();
        assertThat(token.getClaimAsMap("events")).containsKey(EVENT);
        assertThat(token.hasClaim("nonce")).isFalse();
        JsonNode unverified = claims(message.logoutToken());
        assertThat(unverified.path("sid").asString()).isEqualTo(sid);
    }

    private long grantsOf(User user) {
        return jdbc.sql("SELECT COUNT(*) FROM oauth2_authorization WHERE principal_name = ?")
                .param(user.subject())
                .query(Long.class)
                .single();
    }
}
