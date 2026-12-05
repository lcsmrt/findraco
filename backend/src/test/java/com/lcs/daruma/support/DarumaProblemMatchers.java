package com.lcs.daruma.support;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultMatcher;

/** Asserts a Daruma error answer: its status, the problem media type and the {@code urn:daruma:problem:} slug. */
public final class DarumaProblemMatchers {

    private DarumaProblemMatchers() {}

    public static ResultMatcher problem(HttpStatus status, String slug) {
        return result -> {
            status().is(status.value()).match(result);
            content()
                    .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                    .match(result);
            jsonPath("$.type").value("urn:daruma:problem:" + slug).match(result);
        };
    }
}
