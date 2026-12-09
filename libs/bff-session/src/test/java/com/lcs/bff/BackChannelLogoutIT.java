package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.Browser;
import com.lcs.bff.fake.FakeAccount;
import com.lcs.bff.support.AbstractBffIT;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BackChannelLogoutIT extends AbstractBffIT {

    @Test
    void logoutTokenEndsTheSessionWithThatSid() {
        Browser fromSidA = signedIn("42", "sid-a");
        Browser fromSidB = signedIn("42", "sid-b");
        Browser otherUser = signedIn("43", "sid-a");

        int status = browser()
                .post(
                        "/logout/connect/back-channel/account",
                        Map.of("logout_token", ACCOUNT.logoutToken("42", "sid-a")),
                        Map.of())
                .statusCode();

        assertThat(status).isEqualTo(200);
        assertThat(fromSidA.get("/api/test/me").statusCode()).isEqualTo(401);
        assertThat(fromSidB.get("/api/test/me").statusCode()).isEqualTo(200);
        assertThat(otherUser.get("/api/test/me").statusCode()).isEqualTo(200);
    }

    @Test
    void aTokenNotSignedByTheAccountOrNotForThisAppIsRefused() {
        Browser browser = signedIn("42", "sid-a");
        FakeAccount impostor = new FakeAccount("test", "test-secret");

        int forgedStatus = browser()
                .post(
                        "/logout/connect/back-channel/account",
                        Map.of("logout_token", impostor.logoutToken("42", "sid-a")),
                        Map.of())
                .statusCode();
        int otherAppStatus = browser()
                .post(
                        "/logout/connect/back-channel/account",
                        Map.of("logout_token", ACCOUNT.logoutToken("42", "sid-a", "daruma")),
                        Map.of())
                .statusCode();

        assertThat(forgedStatus).isEqualTo(400);
        assertThat(otherAppStatus).isEqualTo(400);
        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(200);
    }
}
