package com.lcs.account.signin;

import static com.lcs.account.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Accounts;
import com.lcs.account.support.AppFlow;
import com.lcs.account.support.Browser;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.databind.json.JsonMapper;

/** Signing in at the account: today's credentials rules and limits, a CSRF-protected form, the way back to the app. */
@TestPropertySource(
        properties = {
            "app.rate-limit.login-ip.capacity=10",
            "app.rate-limit.login-email.capacity=3",
        })
class SignInIT extends AbstractIntegrationTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private Browser browser(String address) {
        return new Browser(mockMvc).from(address);
    }

    private static Map<String, String> credentials(String email, String password) {
        return Map.of("email", email, "password", password);
    }

    @Test
    void wrongPasswordAndUnknownEmailAnswerTheSameProblem() throws Exception {
        User user = accounts.aUser();
        Browser browser = browser("10.0.1.1");

        String wrongPassword = browser.postJson("/api/account/sign-in", credentials(user.email(), "not the password"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "invalid-credentials"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        String unknownEmail = browser.postJson(
                        "/api/account/sign-in", credentials("nobody@example.com", Accounts.PASSWORD))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "invalid-credentials"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Same type and same words: nothing tells which part was wrong.
        assertThat(JSON.readTree(wrongPassword).path("detail"))
                .isEqualTo(JSON.readTree(unknownEmail).path("detail"));
        browser.perform(get("/api/account/me")).andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }

    @Test
    void overTheRateLimitAnswers429() throws Exception {
        User user = accounts.aUser();
        Browser browser = browser("10.0.1.2");

        for (int attempt = 0; attempt < 3; attempt++) {
            browser.postJson("/api/account/sign-in", credentials(user.email(), "wrong"))
                    .andExpect(status().isUnauthorized());
        }

        // The e-mail's bucket is empty: even the right password waits, from any address.
        browser.postJson("/api/account/sign-in", credentials(user.email(), Accounts.PASSWORD))
                .andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"))
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER));
        browser("10.0.1.3")
                .postJson("/api/account/sign-in", credentials(user.email(), Accounts.PASSWORD))
                .andExpect(problem(HttpStatus.TOO_MANY_REQUESTS, "rate-limited"));
    }

    @Test
    void aSignInWithoutTheSessionsCsrfTokenIsRefused() throws Exception {
        User user = accounts.aUser();
        Browser browser = browser("10.0.1.4");
        browser.csrfToken();

        for (String token : List.of("", "forged-token")) {
            browser.perform(post("/api/account/sign-in")
                            .header(Browser.CSRF_HEADER, token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(JSON.writeValueAsString(credentials(user.email(), Accounts.PASSWORD))))
                    .andExpect(status().isForbidden());
        }
        browser.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void signingInOpensASessionAndReturnsToTheAppThatAsked() throws Exception {
        User user = accounts.aUser();
        Browser browser = browser("10.0.1.5");
        AppFlow daruma = new AppFlow(mockMvc, AppFlow.DARUMA);

        browser.perform(daruma.authorizeRequest()).andExpect(status().isFound());
        String before = Accounts.sessionId(browser);
        String next = JSON.readTree(browser.postJson(
                                "/api/account/sign-in",
                                credentials(user.email().toUpperCase(Locale.ROOT), Accounts.PASSWORD))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .path("next")
                .asString();

        // A new session id (no fixation), signed in.
        assertThat(Accounts.sessionId(browser)).isNotEqualTo(before);
        browser.perform(get("/api/account/me")).andExpect(jsonPath("$.email").value(user.email()));
        // `next` is the authorization request on the account's origin; following it hands the app its code.
        assertThat(next).startsWith("http://localhost/oauth2/authorize?");
        assertThat(ConnectorFlow.queryParam(next, "client_id")).isEqualTo(AppFlow.DARUMA);
        String callback =
                browser.perform(get(URI.create(next))).andReturn().getResponse().getRedirectedUrl();
        assertThat(callback).startsWith(daruma.redirectUri() + "?");
        assertThat(ConnectorFlow.queryParam(callback, "code")).isNotBlank();
    }

    @Test
    void signingInDirectlyHasNoWayBack() throws Exception {
        User user = accounts.aUser();

        browser("10.0.1.6")
                .postJson("/api/account/sign-in", credentials(user.email(), Accounts.PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.next").doesNotExist());
    }

    @Test
    void theSessionCookieIsHostOnlyAndTheApiCannotBeFramed() throws Exception {
        User user = accounts.aUser();

        List<String> cookies = browser("10.0.1.7")
                .postJson("/api/account/sign-in", credentials(user.email(), Accounts.PASSWORD))
                .andExpect(header().string("Content-Security-Policy", "frame-ancestors 'none'"))
                .andReturn()
                .getResponse()
                .getHeaders(HttpHeaders.SET_COOKIE);

        String session = cookies.stream()
                .filter(cookie -> cookie.startsWith(Browser.SESSION_COOKIE + "="))
                .reduce((first, last) -> last)
                .orElseThrow();
        assertThat(session)
                .contains("Path=/", "Secure", "HttpOnly", "SameSite=Lax", "Max-Age=2592000")
                .doesNotContain("Domain=");
    }
}
