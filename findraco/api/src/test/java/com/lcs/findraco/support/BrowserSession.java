package com.lcs.findraco.support;

import com.lcs.bff.BffRoutes;
import jakarta.servlet.http.Cookie;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * A browser's session cookie across requests: the app's HTTP session lives in the session store (Spring Session), so
 * a request carries it as the cookie the last response set, never as a container session.
 */
public final class BrowserSession implements RequestPostProcessor {

    private static final String COOKIE = new BffRoutes("findraco").cookie();

    private String value;

    private BrowserSession(String value) {
        this.value = value;
    }

    /** The session a response opened. */
    public static BrowserSession from(MvcResult result) {
        return new BrowserSession(Objects.requireNonNull(cookieOf(result), "the sign-in session"));
    }

    /** Keeps the session id a response moved to (a sign-in changes it). */
    public void follow(MvcResult result) {
        String next = cookieOf(result);
        if (next != null) {
            value = next;
        }
    }

    @Override
    public MockHttpServletRequest postProcessRequest(MockHttpServletRequest request) {
        List<Cookie> cookies =
                new ArrayList<>(request.getCookies() == null ? List.of() : List.of(request.getCookies()));
        cookies.add(new Cookie(COOKIE, value));
        request.setCookies(cookies.toArray(Cookie[]::new));
        return request;
    }

    private static String cookieOf(MvcResult result) {
        return result.getResponse().getHeaders("Set-Cookie").stream()
                .filter(header -> header.startsWith(COOKIE + "="))
                .map(header -> header.substring(COOKIE.length() + 1).split(";", 2)[0])
                .filter(cookie -> !cookie.isEmpty())
                .reduce((first, last) -> last)
                .orElse(null);
    }
}
