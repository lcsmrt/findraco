package com.lcs.account.support;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * The apps' back-channel logout endpoints, faked: one local HTTP server that records every logout token posted to
 * {@code /findraco} or {@code /daruma}, by app.
 */
public final class FakeBackChannel {

    public record Received(String app, String logoutToken) {}

    private final HttpServer server;
    private final List<Received> received = new CopyOnWriteArrayList<>();

    public FakeBackChannel() {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String app = exchange.getRequestURI().getPath().substring(1);
            List<String> tokens = UriComponentsBuilder.newInstance()
                    .query(body)
                    .build()
                    .getQueryParams()
                    .getOrDefault("logout_token", List.of());
            tokens.forEach(token -> received.add(new Received(app, URLDecoder.decode(token, StandardCharsets.UTF_8))));
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();
    }

    public String uri(String app) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + app;
    }

    public List<Received> received() {
        return List.copyOf(received);
    }

    public void clear() {
        received.clear();
    }
}
