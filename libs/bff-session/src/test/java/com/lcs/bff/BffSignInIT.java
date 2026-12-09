package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.Browser;
import com.lcs.bff.support.AbstractBffIT;
import com.lcs.bff.testapp.BffTestApplication;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BffSignInIT extends AbstractBffIT {

    @Test
    void signInGoesToTheAccountWithPkceAndReturnsToTheStartingPath() {
        Browser browser = browser();

        HttpResponse<String> toAccount = browser.get("/api/test/sign-in?return=%2Fplans%2F7%3Ftab%3Dmembers");

        assertThat(toAccount.statusCode()).isEqualTo(302);
        String authorize = location(toAccount);
        assertThat(authorize).startsWith(ACCOUNT.issuer() + "/oauth2/authorize?");
        Map<String, String> query = query(authorize);
        assertThat(query)
                .containsEntry("client_id", "test")
                .containsEntry("response_type", "code")
                .containsEntry("redirect_uri", "http://app.localhost/login/oauth2/code/account")
                .containsEntry("code_challenge_method", "S256")
                .containsKeys("code_challenge", "state", "nonce");

        String code = ACCOUNT.issueCode("42", "sid-1", query.get("nonce"));
        HttpResponse<String> back = browser.get("/login/oauth2/code/account?code=" + code + "&state="
                + URLEncoder.encode(query.get("state"), StandardCharsets.UTF_8));

        assertThat(back.statusCode()).isEqualTo(302);
        assertThat(location(back)).isEqualTo("/plans/7?tab=members");
        HttpResponse<String> me = browser.get("/api/test/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(me.body()).contains("\"subject\":\"42\"");
        assertThat(BffTestApplication.PROVISIONED)
                .containsExactly(new AccountIdentity(ACCOUNT.issuer(), "42", "user42@example.com", "User 42"));
    }

    @Test
    void anUnsafeReturnFallsBackToHome() {
        HttpResponse<String> back = signIn(browser(), "42", "sid-1", "//evil.example/plans");

        assertThat(back.statusCode()).isEqualTo(302);
        assertThat(location(back)).isEqualTo("/");
    }

    @Test
    void theSessionCookieIsHostOnlySecureHttpOnlyAndLax() {
        HttpResponse<String> back = signIn(browser(), "42", "sid-1", "/");

        assertThat(back.headers().allValues("Set-Cookie"))
                .anySatisfy(cookie -> assertThat(cookie)
                        .startsWith(COOKIE + "=")
                        .contains("Path=/", "Secure", "HttpOnly", "SameSite=Lax", "Max-Age=2592000")
                        .doesNotContain("Domain"));
    }

    @Test
    void anUnauthenticatedCallGets401AndNoRedirect() {
        HttpResponse<String> me = browser().get("/api/test/me");
        HttpResponse<String> session = browser().get("/api/test/session");

        assertThat(me.statusCode()).isEqualTo(401);
        assertThat(me.headers().firstValue("Location")).isEmpty();
        assertThat(session.statusCode()).isEqualTo(401);
    }

    @Test
    void stateChangesNeedTheCsrfTokenOfTheSession() {
        Browser browser = signedIn("42", "sid-1");
        HttpResponse<String> session = browser.get("/api/test/session");
        assertThat(session.statusCode()).isEqualTo(200);
        assertThat(session.body())
                .contains("\"csrfHeader\":\"X-CSRF-TOKEN\"", "\"accountUrl\":\"" + ACCOUNT.issuer() + "\"");
        String token = session.body().replaceAll(".*\"csrfToken\":\"([^\"]+)\".*", "$1");

        assertThat(browser.post("/api/test/echo", Map.of(), Map.of()).statusCode())
                .isEqualTo(403);
        assertThat(browser.post("/api/test/echo", Map.of(), Map.of("X-CSRF-TOKEN", token))
                        .statusCode())
                .isEqualTo(200);
    }

    @Test
    void signOutEndsTheSessionAndGoesToTheAccountSignOut() {
        Browser browser = signedIn("42", "sid-1");
        String token = browser.get("/api/test/session").body().replaceAll(".*\"csrfToken\":\"([^\"]+)\".*", "$1");

        HttpResponse<String> signOut = browser.post("/api/test/sign-out", Map.of("_csrf", token), Map.of());

        assertThat(signOut.statusCode()).isEqualTo(302);
        assertThat(location(signOut)).startsWith(ACCOUNT.issuer() + "/connect/logout?id_token_hint=");
        assertThat(query(location(signOut)))
                .containsEntry("client_id", "test")
                .doesNotContainKey("post_logout_redirect_uri");
        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(401);
    }

    @Test
    void whileTheAccountIsDownSignInShowsTheUnavailablePage() {
        ACCOUNT.down();
        clock.advance(Duration.ofSeconds(11));

        HttpResponse<String> signIn = browser().get("/api/test/sign-in?return=%2Fplans");

        assertThat(signIn.statusCode()).isEqualTo(503);
        assertThat(signIn.headers().firstValue("Location")).isEmpty();
        assertThat(signIn.body()).contains("Account unavailable", "/api/test/sign-in?return=/plans");
    }
}
