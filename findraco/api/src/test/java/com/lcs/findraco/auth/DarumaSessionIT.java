package com.lcs.findraco.auth;

import static com.lcs.findraco.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.findraco.auth.controller.AccountRoutes;
import com.lcs.findraco.auth.controller.AuthRoutes;
import com.lcs.findraco.auth.controller.SessionCookies;
import com.lcs.findraco.shared.web.ApiRoutes;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.support.OAuthClientFlow;
import com.lcs.findraco.user.model.User;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The sign-in of the Daruma PWA: its session is a session of the {@code daruma} audience, with its own cookie and a
 * token only Daruma accepts, and it never opens (or is opened by) a findraco session.
 */
@TestPropertySource(properties = {"app.rate-limit.login-email.capacity=3", "app.rate-limit.login-email.period=PT1H"})
class DarumaSessionIT extends AbstractIntegrationTest {

    private static final String DARUMA_COOKIE = "daruma_session";
    private static final String DARUMA_PATH = "/api/account/session/daruma";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    @Autowired
    private DataSource dataSource;

    private ResultActions darumaLogin(String email, String password) throws Exception {
        return submitLogin(DARUMA_PATH + "/login", email, password);
    }

    private ResultActions findracoLogin(String email, String password) throws Exception {
        return submitLogin(AuthRoutes.AUTH + "/login", email, password);
    }

    private ResultActions submitLogin(String path, String email, String password) throws Exception {
        return mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))));
    }

    private ResultActions darumaRefresh(String sessionToken) throws Exception {
        return mockMvc.perform(post(DARUMA_PATH + "/refresh").cookie(new Cookie(DARUMA_COOKIE, sessionToken)));
    }

    private ResultActions findracoRefresh(String sessionToken) throws Exception {
        return mockMvc.perform(
                post(AuthRoutes.AUTH + "/refresh").cookie(new Cookie(SessionCookies.NAME, sessionToken)));
    }

    private static String cookie(ResultActions result, String name) {
        return result.andReturn().getResponse().getCookie(name).getValue();
    }

    private String accessToken(ResultActions result) throws Exception {
        return objectMapper
                .readTree(result.andReturn().getResponse().getContentAsString())
                .get("token")
                .asString();
    }

    @Test
    void loginRefreshWithRotationAndLogout() throws Exception {
        User user = fixtures.aUser();

        ResultActions login = darumaLogin(user.getEmail(), "password").andExpect(status().isOk());
        String first = cookie(login, DARUMA_COOKIE);
        Jwt access = NimbusJwtDecoder.withJwkSource(jwkSource).build().decode(accessToken(login));

        assertThat(access.getIssuer().toString()).isEqualTo("http://localhost");
        assertThat(access.getSubject()).isEqualTo(String.valueOf(user.getId()));
        assertThat(access.getAudience()).containsExactly("http://daruma.localhost/api");
        assertThat(access.getClaimAsStringList("scope")).containsExactlyInAnyOrder("daruma.read", "daruma.write");
        assertThat(access.getExpiresAt().getEpochSecond() - access.getIssuedAt().getEpochSecond())
                .isEqualTo(15 * 60);

        ResultActions refreshed = darumaRefresh(first).andExpect(status().isOk());
        String second = cookie(refreshed, DARUMA_COOKIE);
        assertThat(second).isNotBlank().isNotEqualTo(first);
        assertThat(NimbusJwtDecoder.withJwkSource(jwkSource)
                        .build()
                        .decode(accessToken(refreshed))
                        .getAudience())
                .containsExactly("http://daruma.localhost/api");

        MvcResult logout = mockMvc.perform(post(DARUMA_PATH + "/logout").cookie(new Cookie(DARUMA_COOKIE, second)))
                .andExpect(status().isNoContent())
                .andReturn();
        assertThat(logout.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0");
        darumaRefresh(second).andExpect(problem(HttpStatus.UNAUTHORIZED, "session-invalid"));
    }

    @Test
    void sessionsDoNotCrossProducts() throws Exception {
        User user = fixtures.aUser();
        String findracoToken = cookie(findracoLogin(user.getEmail(), "password"), SessionCookies.NAME);
        String darumaToken = cookie(darumaLogin(user.getEmail(), "password"), DARUMA_COOKIE);

        // A findraco session token never renews a Daruma session, and the reverse.
        darumaRefresh(findracoToken).andExpect(problem(HttpStatus.UNAUTHORIZED, "session-invalid"));
        findracoRefresh(darumaToken).andExpect(problem(HttpStatus.UNAUTHORIZED, "session-invalid"));

        // The refused attempts revoked nothing: each product's own session still renews.
        String renewedFindraco = cookie(findracoRefresh(findracoToken).andExpect(status().isOk()), SessionCookies.NAME);
        String renewedDaruma = cookie(darumaRefresh(darumaToken).andExpect(status().isOk()), DARUMA_COOKIE);

        // Signing out of one product with the other's token ends nothing.
        mockMvc.perform(post(DARUMA_PATH + "/logout").cookie(new Cookie(DARUMA_COOKIE, renewedFindraco)))
                .andExpect(status().isNoContent());
        mockMvc.perform(post(AuthRoutes.AUTH + "/logout").cookie(new Cookie(SessionCookies.NAME, renewedDaruma)))
                .andExpect(status().isNoContent());
        findracoRefresh(renewedFindraco).andExpect(status().isOk());
        darumaRefresh(renewedDaruma).andExpect(status().isOk());

        List<String> audiences = new JdbcTemplate(dataSource)
                .queryForList("SELECT DISTINCT audience FROM user_sessions ORDER BY audience", String.class);
        assertThat(audiences).containsExactly("daruma", "findraco");
    }

    @Test
    void cookieIsHostOnlyOnItsOwnPathAndNeverSentToFindracoRoutes() throws Exception {
        MvcResult login = darumaLogin(fixtures.aUser().getEmail(), "password").andReturn();

        String setCookie = login.getResponse().getHeader(HttpHeaders.SET_COOKIE);

        assertThat(setCookie)
                .startsWith(DARUMA_COOKIE + "=")
                .contains("HttpOnly")
                .contains("Secure")
                .contains("SameSite=Strict")
                .contains("Path=" + DARUMA_PATH)
                .contains("Max-Age=2592000")
                .doesNotContain("Domain");
        assertThat(DARUMA_PATH).isNotEqualTo(AuthRoutes.AUTH).doesNotStartWith(AuthRoutes.AUTH);
        assertThat(AccountRoutes.DARUMA_SESSION).isEqualTo(DARUMA_PATH);
    }

    @Test
    void aDarumaAccessTokenOpensNothingOfFindraco() throws Exception {
        String token = accessToken(darumaLogin(fixtures.aUser().getEmail(), "password"));

        mockMvc.perform(get(ApiRoutes.PLAN).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/mcp")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{}}"))
                .andExpect(status().isUnauthorized());
        assertThat(OAuthClientFlow.claims(token).path("aud").asString()).endsWith("/api");
    }

    @Test
    void wrongPasswordCountsTowardTheLoginRateLimit() throws Exception {
        User user = fixtures.aUser();

        for (int attempt = 0; attempt < 3; attempt++) {
            darumaLogin(user.getEmail(), "wrong").andExpect(problem(HttpStatus.UNAUTHORIZED, "invalid-credentials"));
        }

        darumaLogin(user.getEmail(), "wrong").andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"));
        darumaLogin(user.getEmail(), "password").andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"));
        findracoLogin(user.getEmail(), "password").andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"));
    }

    @Test
    void unknownAccountAndWrongPasswordAnswerTheSame() throws Exception {
        User user = fixtures.aUser();

        MvcResult wrong = darumaLogin(user.getEmail(), "wrong").andReturn();
        MvcResult unknown = darumaLogin("nobody-" + user.getEmail(), "wrong").andReturn();

        assertThat(wrong.getResponse().getStatus())
                .isEqualTo(unknown.getResponse().getStatus());
        JsonNode wrongBody = objectMapper.readTree(wrong.getResponse().getContentAsString());
        JsonNode unknownBody = objectMapper.readTree(unknown.getResponse().getContentAsString());
        assertThat(wrongBody.get("type")).isEqualTo(unknownBody.get("type"));
    }
}
