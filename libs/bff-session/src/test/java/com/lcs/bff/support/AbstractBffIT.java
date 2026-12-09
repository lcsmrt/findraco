package com.lcs.bff.support;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.Browser;
import com.lcs.bff.fake.FakeAccount;
import com.lcs.bff.testapp.BffTestApplication;
import com.lcs.bff.testapp.MutableClock;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

/** The test app on a real port, signed in through the fake account. */
@SpringBootTest(
        classes = BffTestApplication.class,
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "app.bff.app=test",
            "app.bff.origin=http://app.localhost",
            "app.bff.account.client-id=test",
            "app.bff.account.client-secret=test-secret",
            "spring.session.jdbc.initialize-schema=always",
            "server.tomcat.use-relative-redirects=true"
        })
@Import(TestcontainersConfig.class)
public abstract class AbstractBffIT {

    protected static final String COOKIE = "__Host-TESTSESSION";
    protected static final FakeAccount ACCOUNT = new FakeAccount("test", "test-secret");

    @DynamicPropertySource
    static void account(DynamicPropertyRegistry registry) {
        registry.add("app.bff.account.issuer", ACCOUNT::issuer);
    }

    @LocalServerPort
    private int port;

    @Autowired
    protected MutableClock clock;

    @BeforeEach
    void resetAccount() {
        ACCOUNT.reset();
        clock.reset();
        BffTestApplication.PROVISIONED.clear();
    }

    protected Browser browser() {
        return new Browser("http://localhost:" + port, COOKIE);
    }

    /** Signs in as the account would: the app's redirect, a code for that user, the app's callback. */
    protected HttpResponse<String> signIn(Browser browser, String subject, String sid, String returnPath) {
        HttpResponse<String> toAccount =
                browser.get("/api/test/sign-in?return=" + URLEncoder.encode(returnPath, StandardCharsets.UTF_8));
        assertThat(toAccount.statusCode()).isEqualTo(302);
        Map<String, String> query = query(location(toAccount));
        String code = ACCOUNT.issueCode(subject, sid, query.get("nonce"));
        return browser.get("/login/oauth2/code/account?code=" + code + "&state="
                + URLEncoder.encode(query.get("state"), StandardCharsets.UTF_8));
    }

    protected Browser signedIn(String subject, String sid) {
        Browser browser = browser();
        assertThat(signIn(browser, subject, sid, "/").statusCode()).isEqualTo(302);
        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(200);
        return browser;
    }

    protected static String location(HttpResponse<String> response) {
        return response.headers().firstValue("Location").orElseThrow();
    }

    protected static Map<String, String> query(String url) {
        MultiValueMap<String, String> params =
                UriComponentsBuilder.fromUriString(url).build().getQueryParams();
        return params.toSingleValueMap().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, entry -> URLDecoder.decode(entry.getValue(), StandardCharsets.UTF_8)));
    }
}
