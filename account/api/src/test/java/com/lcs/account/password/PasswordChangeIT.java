package com.lcs.account.password;

import static com.lcs.account.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Accounts;
import com.lcs.account.support.AppFlow;
import com.lcs.account.support.Browser;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.user.model.User;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;

class PasswordChangeIT extends AbstractIntegrationTest {

    @Autowired
    private JdbcClient jdbc;

    private static Map<String, String> change(String current, String next) {
        return Map.of("currentPassword", current, "newPassword", next);
    }

    @Test
    void keepsThisSessionAndEndsEverythingElse() throws Exception {
        User user = accounts.aUser();
        User someoneElse = accounts.aUser();
        Browser here = accounts.signedIn(user);
        Browser elsewhere = accounts.signedIn(user);
        Browser theirs = accounts.signedIn(someoneElse);
        AppFlow findraco = new AppFlow(mockMvc, AppFlow.FINDRACO);
        String appHere = findraco.signIn(here).path("refresh_token").asString();
        String appElsewhere = new AppFlow(mockMvc, AppFlow.DARUMA)
                .signIn(elsewhere)
                .path("refresh_token")
                .asString();
        ConnectorFlow connector = new ConnectorFlow(mockMvc, accounts);
        String claude = connector.connect(user).path("refresh_token").asString();
        String theirApp = findraco.signIn(theirs).path("refresh_token").asString();

        here.postJson("/api/account/password", change(Accounts.PASSWORD, "a brand new password"))
                .andExpect(status().isNoContent());

        // This browser stays signed in; the user's other session is gone.
        here.perform(get("/api/account/me")).andExpect(jsonPath("$.id").value(user.id()));
        elsewhere.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
        assertThat(accounts.sessionsOf(user)).isEqualTo(1);
        // Every grant of the user ends, apps and connectors alike, this browser's app included.
        assertThat(grantsOf(user)).isZero();
        findraco.refresh(appHere)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_grant"));
        new AppFlow(mockMvc, AppFlow.DARUMA).refresh(appElsewhere).andExpect(status().isBadRequest());
        connector.refresh(claude, ConnectorFlow.CLIENT_ID).andExpect(status().isBadRequest());
        // Nobody else is touched.
        theirs.perform(get("/api/account/me")).andExpect(status().isOk());
        findraco.refresh(theirApp).andExpect(status().isOk());
    }

    @Test
    void theCurrentPasswordMustBeRight() throws Exception {
        User user = accounts.aUser();
        Browser browser = accounts.signedIn(user);

        browser.postJson("/api/account/password", change("not my password", "a brand new password"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "current-password-wrong"))
                .andExpect(jsonPath("$.field").value("currentPassword"));
        browser.postJson("/api/account/password", change(Accounts.PASSWORD, "short"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        // Without the session's CSRF token nothing changes.
        browser.perform(post("/api/account/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"password\",\"newPassword\":\"a brand new password\"}"))
                .andExpect(status().isForbidden());
        new Browser(mockMvc)
                .postJson("/api/account/sign-in", Map.of("email", user.email(), "password", Accounts.PASSWORD))
                .andExpect(status().isOk());
    }

    @Test
    void signedOutBrowsersCannotChangeAPassword() throws Exception {
        new Browser(mockMvc)
                .postJson("/api/account/password", change(Accounts.PASSWORD, "a brand new password"))
                .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
    }

    private long grantsOf(User user) {
        return jdbc.sql("SELECT COUNT(*) FROM oauth2_authorization WHERE principal_name = ?")
                .param(user.subject())
                .query(Long.class)
                .single();
    }
}
