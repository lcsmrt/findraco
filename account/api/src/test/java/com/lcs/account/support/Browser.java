package com.lcs.account.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.servlet.http.Cookie;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;

/**
 * One browser: it keeps the cookies the account sets and sends them back, as a browser does across requests (MockMvc
 * on its own forgets them). The account session lives in Spring Session, which reads only its cookie.
 */
public final class Browser {

    public static final String SESSION_COOKIE = "__Host-ASESSION";
    public static final String CSRF_HEADER = "X-CSRF-TOKEN";

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final MockMvc mockMvc;
    private final Map<String, String> cookies = new LinkedHashMap<>();
    private String remoteAddress = "127.0.0.1";

    public Browser(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    /** This browser's requests come from {@code address} (each rate-limit test uses its own). */
    public Browser from(String address) {
        this.remoteAddress = address;
        return this;
    }

    public ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
        String address = remoteAddress;
        request.with(sent -> {
            sent.setRemoteAddr(address);
            return sent;
        });
        cookies.forEach((name, value) -> request.cookie(new Cookie(name, value)));
        ResultActions result = mockMvc.perform(request);
        remember(result.andReturn().getResponse());
        return result;
    }

    /** The CSRF token of this browser's session, as the account's pages read it before posting. */
    public String csrfToken() throws Exception {
        String body =
                perform(get("/api/account/session")).andReturn().getResponse().getContentAsString();
        return JSON.readTree(body).path("csrfToken").asString();
    }

    /** A JSON post as the account's pages send it: with the session's CSRF token. */
    public ResultActions postJson(String path, Object body) throws Exception {
        String token = csrfToken();
        return perform(post(path)
                .header(CSRF_HEADER, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(JSON.writeValueAsString(body)));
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
