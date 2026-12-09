package com.lcs.findraco.support;

import com.lcs.findraco.auth.service.JwtService;
import com.lcs.findraco.user.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Signs a request in as a user, the way the app's web is signed in. Every IT goes through {@link #asUser}, so how the
 * web is signed in changes here alone. Until the app runs on the account's session, that is still its own access
 * token.
 */
@TestComponent
public class TestSessions {

    @Autowired
    private JwtService jwtService;

    public RequestPostProcessor asUser(User user) {
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(user.getId()));
            return request;
        };
    }
}
