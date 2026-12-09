package com.lcs.bff.fake;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * A browser against an app on a real port: it follows no redirect and keeps the one session cookie the app sets
 * ({@code __Host-} cookies are Secure, which a client over plain HTTP would not send back by itself).
 */
public final class Browser {

    private final String base;
    private final String cookieName;
    private final HttpClient http =
            HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
    private volatile String cookie;

    public Browser(String base, String cookieName) {
        this.base = base;
        this.cookieName = cookieName;
    }

    public HttpResponse<String> get(String path) {
        return send(HttpRequest.newBuilder(URI.create(base + path)).GET(), Map.of());
    }

    public HttpResponse<String> post(String path, Map<String, String> form, Map<String, String> headers) {
        String body = form.entrySet().stream()
                .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return send(
                HttpRequest.newBuilder(URI.create(base + path))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)),
                headers);
    }

    public boolean hasSession() {
        return cookie != null;
    }

    private HttpResponse<String> send(HttpRequest.Builder request, Map<String, String> headers) {
        headers.forEach(request::header);
        if (cookie != null) {
            request.header("Cookie", cookieName + "=" + cookie);
        }
        HttpResponse<String> response;
        try {
            response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        }
        response.headers().allValues("Set-Cookie").stream()
                .filter(header -> header.startsWith(cookieName + "="))
                .forEach(this::keep);
        return response;
    }

    private void keep(String header) {
        String value = header.substring(cookieName.length() + 1).split(";", 2)[0];
        cookie = value.isEmpty() || header.contains("Max-Age=0") ? null : value;
    }
}
