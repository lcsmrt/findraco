package com.lcs.daruma.character;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.account.controller.DarumaAccountRoutes;
import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.controller.TrainingRoutes;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/** Who may read Início, Ficha, Semana, Treino and the export: the read scope on a token for the API audience. */
class ReadRoutesAuthIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-auth";

    private static final List<String> READ_ROUTES = List.of(
            CharacterRoutes.HOME,
            CharacterRoutes.SHEET,
            CharacterRoutes.WEEK,
            TrainingRoutes.TRAINING,
            DarumaAccountRoutes.EXPORT);

    @Test
    void withoutATokenTheAnswerIsAnUnauthenticatedDarumaProblem() throws Exception {
        for (String route : READ_ROUTES) {
            mockMvc.perform(get(route)).andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
            mockMvc.perform(get(route).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                    .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
        }
    }

    @Test
    void aTokenForAnotherAudienceIsUnauthenticated() throws Exception {
        String mcpToken = token(PLAYER, MCP_AUDIENCE, READ_WRITE);

        for (String route : READ_ROUTES) {
            mockMvc.perform(get(route).header(HttpHeaders.AUTHORIZATION, "Bearer " + mcpToken))
                    .andExpect(problem(HttpStatus.UNAUTHORIZED, "unauthenticated"));
        }
    }

    @Test
    void readingNeedsTheReadScope() throws Exception {
        String writeOnly = apiToken(PLAYER, List.of("daruma.write"));

        for (String route : READ_ROUTES) {
            mockMvc.perform(get(route).header(HttpHeaders.AUTHORIZATION, "Bearer " + writeOnly))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void aReadScopeTokenReadsEveryRoute() throws Exception {
        String readOnly = apiToken(PLAYER, List.of("daruma.read"));

        for (String route : READ_ROUTES) {
            mockMvc.perform(get(route).header(HttpHeaders.AUTHORIZATION, "Bearer " + readOnly))
                    .andExpect(status().isOk());
        }
    }
}
