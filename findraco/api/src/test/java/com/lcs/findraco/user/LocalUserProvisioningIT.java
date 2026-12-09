package com.lcs.findraco.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.lcs.bff.BffRoutes;
import com.lcs.findraco.plan.model.Plan;
import com.lcs.findraco.shared.web.ApiRoutes;
import com.lcs.findraco.support.AbstractIntegrationTest;
import com.lcs.findraco.user.model.User;
import jakarta.servlet.http.Cookie;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.UriComponentsBuilder;

/** A sign-in through the account opens findraco on the local user whose id is the account's {@code sub}. */
class LocalUserProvisioningIT extends AbstractIntegrationTest {

    private static final String COOKIE = new BffRoutes("findraco").cookie();

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void existingUserKeepsTheirPlans() throws Exception {
        User user = fixtures.aUser();
        Plan plan = fixtures.aPlan(user);

        Cookie session = signIn(String.valueOf(user.getId()));
        MockHttpServletResponse plans =
                mockMvc.perform(get(ApiRoutes.PLAN).cookie(session)).andReturn().getResponse();

        assertThat(plans.getStatus()).isEqualTo(200);
        assertThat(plans.getContentAsString())
                .contains("\"id\":" + plan.getId())
                .contains(plan.getName());
        assertThat(jdbc.queryForObject("SELECT email FROM users WHERE id = ?", String.class, user.getId()))
                .isEqualTo("user" + user.getId() + "@example.com");
    }

    @Test
    void aNewAccountUserGetsTheirFirstPlan() throws Exception {
        long id = 900_001;

        Cookie session = signIn(String.valueOf(id));
        int status = mockMvc.perform(get(ApiRoutes.PLAN).cookie(session))
                .andReturn()
                .getResponse()
                .getStatus();

        assertThat(status).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT name FROM users WHERE id = ?", String.class, id))
                .isEqualTo("User " + id);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM plans WHERE created_by = ?", Integer.class, id))
                .isEqualTo(1);
    }

    /** The web's sign-in: findraco's redirect, the account's code for this subject, findraco's callback. */
    private Cookie signIn(String subject) throws Exception {
        MockHttpServletResponse toAccount = mockMvc.perform(
                        get("/api/findraco/sign-in").param("return", "/plans"))
                .andReturn()
                .getResponse();
        assertThat(toAccount.getStatus()).isEqualTo(302);
        Map<String, String> query = UriComponentsBuilder.fromUriString(toAccount.getRedirectedUrl())
                .build()
                .getQueryParams()
                .toSingleValueMap()
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, entry -> URLDecoder.decode(entry.getValue(), StandardCharsets.UTF_8)));
        String code = ACCOUNT.issueCode(subject, "sid-" + subject, query.get("nonce"));

        MockHttpServletResponse back = mockMvc.perform(get("/login/oauth2/code/account")
                        .param("code", code)
                        .param("state", query.get("state"))
                        .cookie(cookie(toAccount)))
                .andReturn()
                .getResponse();
        assertThat(back.getStatus()).isEqualTo(302);
        assertThat(back.getRedirectedUrl()).isEqualTo("/plans");
        return cookie(back);
    }

    private static Cookie cookie(MockHttpServletResponse response) {
        String header = response.getHeaders("Set-Cookie").stream()
                .filter(value -> value.startsWith(COOKIE + "="))
                .reduce((first, last) -> last)
                .orElseThrow();
        return new Cookie(COOKIE, header.substring(COOKIE.length() + 1).split(";", 2)[0]);
    }
}
