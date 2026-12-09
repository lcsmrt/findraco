package com.lcs.daruma.night;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.support.TestSessions;
import jakarta.servlet.http.Cookie;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.UriComponentsBuilder;

/** A sign-in through the account opens Daruma on the player of (the account, the account's {@code sub}). */
class AccountPlayerProvisioningIT extends AbstractDarumaIT {

    @Test
    void existingPlayerKeepsTheirRecords() throws Exception {
        long player = player("42");
        fact(player, gameToday().minusDays(1), "fiz", Instant.now(), "America/Sao_Paulo");

        Cookie session = signIn("42");
        MockHttpServletResponse home = mockMvc.perform(get(CharacterRoutes.HOME).cookie(session))
                .andReturn()
                .getResponse();

        assertThat(home.getStatus()).isEqualTo(200);
        assertThat(count("players")).isEqualTo(1);
        assertThat(count("night_facts")).isEqualTo(1);
        assertThat(darumaJdbc
                        .sql("SELECT id FROM players WHERE issuer = :issuer AND subject = '42'")
                        .param("issuer", ISSUER)
                        .query(Long.class)
                        .single())
                .isEqualTo(player);
    }

    @Test
    void aNewAccountUserBecomesAPlayer() throws Exception {
        Cookie session = signIn("900001");
        int status = mockMvc.perform(get(CharacterRoutes.HOME).cookie(session))
                .andReturn()
                .getResponse()
                .getStatus();

        assertThat(status).isEqualTo(200);
        assertThat(darumaJdbc
                        .sql("SELECT count(*) FROM players WHERE issuer = :issuer AND subject = '900001'")
                        .param("issuer", ISSUER)
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
    }

    /** The web's sign-in: Daruma's redirect, the account's code for this subject, Daruma's callback. */
    private Cookie signIn(String subject) throws Exception {
        MockHttpServletResponse toAccount = mockMvc.perform(
                        get("/api/daruma/sign-in").param("return", "/semana"))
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
        assertThat(back.getRedirectedUrl()).isEqualTo("/semana");
        return cookie(back);
    }

    private static Cookie cookie(MockHttpServletResponse response) {
        String header = response.getHeaders("Set-Cookie").stream()
                .filter(value -> value.startsWith(TestSessions.COOKIE + "="))
                .reduce((first, last) -> last)
                .orElseThrow();
        return new Cookie(
                TestSessions.COOKIE,
                header.substring(TestSessions.COOKIE.length() + 1).split(";", 2)[0]);
    }
}
