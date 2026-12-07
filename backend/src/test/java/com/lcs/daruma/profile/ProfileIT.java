package com.lcs.daruma.profile;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.lcs.daruma.profile.controller.ProfileRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

/** Who the player is and what they aim for: stored through Claude, the companion also through the app. */
class ProfileIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-profile";

    @Test
    void targetsAreStoredAsANewRowFromTheGivenDateCopyingWhatIsNotNamed() throws Exception {
        JsonNode first = mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of("treinos_semana", 4, "a_partir_de", "2026-12-14", "despertar", Map.of("seg", "07:00")));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "dias_leitura_semana",
                                6,
                                "a_partir_de",
                                "2026-12-21",
                                "despertar",
                                java.util.Collections.singletonMap("seg", null)));

        assertThat(first.path("result").path("effectiveFrom").asString()).isEqualTo("2026-12-14");
        assertThat(first.path("narracao").asString()).contains("4 treinos").contains("5 dias de leitura");
        List<Map<String, Object>> rows = darumaJdbc
                .sql(
                        "SELECT effective_from::text AS effective_from, training_per_week::text AS training, reading_days_per_week::text AS reading, "
                                + "wake_mon::text AS wake_mon FROM player_settings ORDER BY effective_from")
                .query()
                .listOfRows();
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0))
                .containsEntry("effective_from", "2026-12-14")
                .containsEntry("training", "4")
                .containsEntry("reading", "5")
                .containsEntry("wake_mon", "07:00:00");
        assertThat(rows.get(1))
                .containsEntry("effective_from", "2026-12-21")
                .containsEntry("training", "4")
                .containsEntry("reading", "6")
                .containsEntry("wake_mon", null);
    }

    @Test
    void theCompanionIsSavedFromTheAppAndTheProfileKeepsWhatIsNotNamed() throws Exception {
        mcpClient(PLAYER, READ_WRITE).callJson("configurar_perfil", Map.of("nascimento", "1990-05-03", "sexo", "M"));

        mockMvc.perform(put(ProfileRoutes.COMPANION)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companion\":\"dog\"}"))
                .andExpect(jsonPath("$.companion").value("dog"))
                .andExpect(jsonPath("$.birthDate").value("1990-05-03"))
                .andExpect(jsonPath("$.sex").value("M"));
        mockMvc.perform(put(ProfileRoutes.COMPANION)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companion\":\"bird\"}"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("companion"));

        Map<String, Object> row = darumaJdbc
                .sql("SELECT companion, sex, birth_date::text AS birth_date FROM player_profile")
                .query()
                .singleRow();
        assertThat(row)
                .containsEntry("companion", "dog")
                .containsEntry("sex", "M")
                .containsEntry("birth_date", "1990-05-03");
    }
}
