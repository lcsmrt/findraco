package com.lcs.bff;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Whether the account answers, asked before a sign-in sends the browser there: a dead host would show the user a proxy
 * error instead of the app's own "account unavailable" page. It asks for the account's signing keys, which every app
 * needs anyway, and remembers the answer for {@link #CACHE}.
 */
public class AccountHealth {

    static final Duration CACHE = Duration.ofSeconds(10);
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    private record Probe(boolean up, Instant at) {}

    private final URI probeUri;
    private final Clock clock;
    private final HttpClient http;
    private final AtomicReference<Probe> last = new AtomicReference<>();

    public AccountHealth(URI probeUri, Clock clock) {
        this.probeUri = probeUri;
        this.clock = clock;
        this.http = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public boolean isUp() {
        Instant now = clock.instant();
        Probe probe = last.get();
        // A probe from after now (the clock was set back) is as stale as an old one.
        if (probe == null
                || now.isBefore(probe.at())
                || !now.isBefore(probe.at().plus(CACHE))) {
            probe = new Probe(probe(), now);
            last.set(probe);
        }
        return probe.up();
    }

    private boolean probe() {
        HttpRequest request =
                HttpRequest.newBuilder(probeUri).timeout(TIMEOUT).GET().build();
        try {
            int status =
                    http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            return status >= 200 && status < 300;
        } catch (IOException failure) {
            return false;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
