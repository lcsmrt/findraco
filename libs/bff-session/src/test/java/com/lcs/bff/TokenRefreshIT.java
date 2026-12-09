package com.lcs.bff;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.bff.fake.Browser;
import com.lcs.bff.fake.FakeAccount.RefreshMode;
import com.lcs.bff.support.AbstractBffIT;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TokenRefreshIT extends AbstractBffIT {

    private static final Duration PAST_EXPIRY = Duration.ofMinutes(16);

    @Test
    void concurrentRequestsRefreshOnce() throws Exception {
        Browser browser = signedIn("42", "sid-1");
        clock.advance(PAST_EXPIRY);
        ACCOUNT.refreshDelay(Duration.ofMillis(500));

        List<Callable<Integer>> requests = IntStream.range(0, 8)
                .<Callable<Integer>>mapToObj(
                        i -> () -> browser.get("/api/test/me").statusCode())
                .toList();
        List<Integer> statuses;
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            statuses =
                    pool.invokeAll(requests).stream().map(TokenRefreshIT::join).toList();
        }

        assertThat(statuses).containsOnly(200);
        assertThat(ACCOUNT.refreshes()).isEqualTo(1);
    }

    @Test
    void invalidGrantEndsTheSession() {
        Browser browser = signedIn("42", "sid-1");
        clock.advance(PAST_EXPIRY);
        ACCOUNT.refreshMode(RefreshMode.INVALID_GRANT);

        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(401);

        ACCOUNT.refreshMode(RefreshMode.OK);
        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(401);
    }

    @Test
    void anAccountThatCannotAnswerKeepsTheSession() {
        Browser browser = signedIn("42", "sid-1");
        clock.advance(PAST_EXPIRY);
        ACCOUNT.refreshMode(RefreshMode.SERVER_ERROR);

        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(200);
        assertThat(browser.get("/api/test/me").statusCode()).isEqualTo(200);
        assertThat(ACCOUNT.refreshes()).isEqualTo(2);
    }

    private static Integer join(Future<Integer> status) {
        try {
            return status.get();
        } catch (Exception failure) {
            throw new IllegalStateException(failure);
        }
    }
}
