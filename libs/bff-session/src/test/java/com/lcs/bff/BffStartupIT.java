package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.Browser;
import com.lcs.bff.support.TestcontainersConfig;
import com.lcs.bff.testapp.BffTestApplication;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/** The account is down from the start: nothing listens on its port. */
@SpringBootTest(
        classes = BffTestApplication.class,
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "app.bff.app=test",
            "app.bff.origin=http://app.localhost",
            "app.bff.account.issuer=http://127.0.0.1:1",
            "app.bff.account.client-id=test",
            "app.bff.account.client-secret=test-secret",
            "spring.session.jdbc.initialize-schema=always"
        })
@Import(TestcontainersConfig.class)
class BffStartupIT {

    @LocalServerPort
    private int port;

    @Test
    void startsWithTheProviderDown() {
        Browser browser = new Browser("http://localhost:" + port, "__Host-TESTSESSION");

        HttpResponse<String> signIn = browser.get("/api/test/sign-in?return=%2F");

        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(401);
        assertThat(signIn.statusCode()).isEqualTo(503);
        assertThat(signIn.body()).contains("Account unavailable");
    }
}
