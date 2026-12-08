package com.lcs.account.support;

import jakarta.servlet.http.Cookie;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * One browser: it keeps the cookies the account sets and sends them back, as a browser does across requests (MockMvc
 * on its own forgets them). The account session lives in Spring Session, which reads only its cookie.
 */
public final class Browser {

    public static final String SESSION_COOKIE = "__Host-ASESSION";

    private final MockMvc mockMvc;
    private final Map<String, String> cookies = new LinkedHashMap<>();

    public Browser(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    public ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
        cookies.forEach((name, value) -> request.cookie(new Cookie(name, value)));
        ResultActions result = mockMvc.perform(request);
        remember(result.andReturn().getResponse());
        return result;
    }

    public void setCookie(String name, String value) {
        cookies.put(name, value);
    }

    public @Nullable String cookie(String name) {
        return cookies.get(name);
    }

    private void remember(MockHttpServletResponse response) {
        List<String> headers = response.getHeaders(HttpHeaders.SET_COOKIE);
        for (String header : headers) {
            String pair = header.split(";", 2)[0];
            int equals = pair.indexOf('=');
            String name = pair.substring(0, equals).strip();
            String value = pair.substring(equals + 1).strip();
            if (value.isEmpty() || header.contains("Max-Age=0")) {
                cookies.remove(name);
            } else {
                cookies.put(name, value);
            }
        }
    }
}
