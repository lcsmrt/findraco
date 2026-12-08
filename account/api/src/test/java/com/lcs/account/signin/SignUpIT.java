package com.lcs.account.signin;

import static com.lcs.account.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Browser;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;

class SignUpIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcClient jdbc;

    @Test
    void registersWithTodaysRulesAndSignsIn() throws Exception {
        Browser browser = new Browser(mockMvc);

        browser.postJson(
                        "/api/account/sign-up",
                        Map.of("name", "Ana", "email", "Ana@Example.COM", "password", "a good password"))
                .andExpect(status().isCreated());

        // Signed in at once, with the e-mail in its one spelling and the password stored as an Argon2 hash.
        browser.perform(get("/api/account/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.name").value("Ana"));
        String hash = jdbc.sql("SELECT password_hash FROM users WHERE email = 'ana@example.com'")
                .query(String.class)
                .single();
        assertThat(hash).startsWith("{argon2}");

        // The same e-mail in another spelling is taken; a short password breaks the policy.
        new Browser(mockMvc)
                .postJson(
                        "/api/account/sign-up",
                        Map.of("name", "Other", "email", "ANA@example.com", "password", "another password"))
                .andExpect(problem(HttpStatus.CONFLICT, "email-taken"));
        new Browser(mockMvc)
                .postJson(
                        "/api/account/sign-up", Map.of("name", "Bia", "email", "bia@example.com", "password", "short"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("password"))
                .andExpect(jsonPath("$.errors[0].code").value("PasswordLength"));
        new Browser(mockMvc)
                .postJson(
                        "/api/account/sign-up",
                        Map.of("name", "Cid", "email", "not-an-email", "password", "a good one!"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
    }
}
