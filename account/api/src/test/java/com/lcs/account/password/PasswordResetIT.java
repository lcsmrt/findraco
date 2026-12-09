package com.lcs.account.password;

import static com.lcs.account.support.ProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.account.support.AbstractIntegrationTest;
import com.lcs.account.support.Accounts;
import com.lcs.account.support.AppFlow;
import com.lcs.account.support.Browser;
import com.lcs.account.support.ConnectorFlow;
import com.lcs.account.support.InMemoryMailConfig;
import com.lcs.account.support.RecordingMailSender;
import com.lcs.account.user.model.User;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;

@Import(InMemoryMailConfig.class)
class PasswordResetIT extends AbstractIntegrationTest {

    @Autowired
    private RecordingMailSender mail;

    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void forgetMail() {
        mail.sent.clear();
    }

    @Test
    void resetMailLinksToTheAccount() throws Exception {
        User user = accounts.aUser();

        new Browser(mockMvc)
                .postJson(
                        "/api/account/forgot-password",
                        Map.of("email", user.email(), "language", "pt-BR", "clientId", AppFlow.DARUMA))
                .andExpect(status().isNoContent());
        new Browser(mockMvc)
                .postJson("/api/account/forgot-password", Map.of("email", "nobody@example.com"))
                .andExpect(status().isNoContent());

        SimpleMailMessage message = mail.sentTo(user.email(), 1).getFirst();
        String link = RecordingMailSender.linkOf(message);
        // On the account's host, naming the app the user came from, in the page's language.
        assertThat(link).startsWith("http://localhost/reset-password?token=");
        assertThat(ConnectorFlow.queryParam(link, "client_id")).isEqualTo(AppFlow.DARUMA);
        assertThat(message.getSubject()).isEqualTo("Redefina a sua senha");
        assertThat(mail.sent).hasSize(1);
        mockMvc.perform(get("/api/account/reset-password/validate")
                        .param("token", ConnectorFlow.queryParam(link, "token")))
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    void anUnknownClientIsLeftOutOfTheLink() throws Exception {
        User user = accounts.aUser();

        new Browser(mockMvc)
                .postJson(
                        "/api/account/forgot-password",
                        Map.of("email", user.email(), "clientId", "https://evil.example/app"))
                .andExpect(status().isNoContent());

        String link = RecordingMailSender.linkOf(mail.sentTo(user.email(), 1).getFirst());
        assertThat(link).doesNotContain("client_id");
    }

    @Test
    void aResetEndsEverythingAndSignsThisBrowserIn() throws Exception {
        User user = accounts.aUser();
        Browser elsewhere = accounts.signedIn(user);
        new AppFlow(mockMvc, AppFlow.FINDRACO).signIn(elsewhere);
        new Browser(mockMvc)
                .postJson("/api/account/forgot-password", Map.of("email", user.email()))
                .andExpect(status().isNoContent());
        String token = ConnectorFlow.queryParam(
                RecordingMailSender.linkOf(mail.sentTo(user.email(), 1).getFirst()), "token");
        Browser here = new Browser(mockMvc);

        here.postJson("/api/account/reset-password", Map.of("token", token, "password", "a brand new password"))
                .andExpect(status().isNoContent());

        here.perform(get("/api/account/me")).andExpect(jsonPath("$.id").value(user.id()));
        elsewhere.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
        assertThat(grantsOf(user)).isZero();
        // The link is single use, and the new password signs in.
        here.postJson("/api/account/reset-password", Map.of("token", token, "password", "yet another password"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "reset-token-invalid"));
        new Browser(mockMvc)
                .postJson("/api/account/sign-in", Map.of("email", user.email(), "password", "a brand new password"))
                .andExpect(status().isOk());
        new Browser(mockMvc)
                .postJson("/api/account/sign-in", Map.of("email", user.email(), "password", Accounts.PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    private long grantsOf(User user) {
        return jdbc.sql("SELECT COUNT(*) FROM oauth2_authorization WHERE principal_name = ?")
                .param(user.subject())
                .query(Long.class)
                .single();
    }
}
