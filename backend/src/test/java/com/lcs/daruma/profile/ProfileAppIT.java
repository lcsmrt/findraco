package com.lcs.daruma.profile;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.profile.controller.ProfileRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** The profile screen's API: one read and the four writes that reuse what Claude's tools call. */
class ProfileAppIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-profile-app";

    private ResultActions readProfile() throws Exception {
        return mockMvc.perform(get(ProfileRoutes.PROFILE).with(asPlayer(PLAYER)));
    }

    @Test
    void readsEverythingTheFormShows() throws Exception {
        LocalDate today = gameToday();
        mcpClient(PLAYER, READ_WRITE)
                .callJson("configurar_perfil", Map.of("nascimento", "1990-05-03", "sexo", "M", "animal", "cachorro"));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "treinos_semana",
                                4,
                                "dias_leitura_semana",
                                3,
                                "despertar",
                                Map.of("seg", "06:30", "dom", "08:00"),
                                "a_partir_de",
                                today.minusDays(7).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_peso",
                        Map.of("kg", 82.5, "dia", today.minusDays(1).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_vo2max",
                        Map.of(
                                "fonte",
                                "laboratorio",
                                "valor",
                                48.2,
                                "dia",
                                today.minusDays(2).toString()));

        readProfile()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.birthDate").value("1990-05-03"))
                .andExpect(jsonPath("$.sex").value("M"))
                .andExpect(jsonPath("$.companion").value("dog"))
                .andExpect(jsonPath("$.targets.effectiveFrom")
                        .value(today.minusDays(7).toString()))
                .andExpect(jsonPath("$.targets.trainingPerWeek").value(4))
                .andExpect(jsonPath("$.targets.readingDaysPerWeek").value(3))
                .andExpect(jsonPath("$.targets.wake.MONDAY").value("06:30"))
                .andExpect(jsonPath("$.targets.wake.SUNDAY").value("08:00"))
                .andExpect(jsonPath("$.targets.wake.TUESDAY").doesNotExist())
                .andExpect(jsonPath("$.weight.day").value(today.minusDays(1).toString()))
                .andExpect(jsonPath("$.weight.kg").value(82.5))
                .andExpect(jsonPath("$.vo2max.day").value(today.minusDays(2).toString()))
                .andExpect(jsonPath("$.vo2max.value").value(48.2))
                .andExpect(jsonPath("$.vo2max.source").value("lab"));
    }

    @Test
    void nothingStoredReadsNullsAndDefaults() throws Exception {
        readProfile()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.birthDate").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.sex").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.companion").value("cat"))
                .andExpect(jsonPath("$.targets.effectiveFrom").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.targets.trainingPerWeek").value(3))
                .andExpect(jsonPath("$.targets.readingDaysPerWeek").value(5))
                .andExpect(jsonPath("$.targets.wake").isEmpty())
                .andExpect(jsonPath("$.weight").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.vo2max").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void targetsReadAreTheRowAlreadyInForce() throws Exception {
        LocalDate today = gameToday();
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "treinos_semana",
                                4,
                                "a_partir_de",
                                today.minusDays(14).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "treinos_semana",
                                5,
                                "a_partir_de",
                                today.minusDays(3).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "treinos_semana",
                                6,
                                "a_partir_de",
                                today.plusDays(7).toString()));

        readProfile()
                .andExpect(jsonPath("$.targets.trainingPerWeek").value(5))
                .andExpect(jsonPath("$.targets.effectiveFrom")
                        .value(today.minusDays(3).toString()));
    }

    @Test
    void vo2maxReadCarriesTheCooperDistanceOnlyForCooper() throws Exception {
        LocalDate today = gameToday();
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_vo2max",
                        Map.of(
                                "fonte",
                                "cooper",
                                "distancia_m",
                                2800,
                                "dia",
                                today.minusDays(1).toString()));

        readProfile()
                .andExpect(jsonPath("$.vo2max.source").value("cooper"))
                .andExpect(jsonPath("$.vo2max.value").value(51.3))
                .andExpect(jsonPath("$.vo2max.cooperDistanceMeters").value(2800));

        mcpClient(PLAYER, READ_WRITE)
                .callJson("registrar_vo2max", Map.of("fonte", "relogio", "valor", 45.0, "dia", today.toString()));

        readProfile()
                .andExpect(jsonPath("$.vo2max.source").value("watch"))
                .andExpect(jsonPath("$.vo2max.cooperDistanceMeters").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void putProfileChangesOnlyWhatIsSent() throws Exception {
        mcpClient(PLAYER, READ_WRITE)
                .callJson("configurar_perfil", Map.of("nascimento", "1990-05-03", "sexo", "M", "animal", "cachorro"));

        mockMvc.perform(put(ProfileRoutes.PROFILE)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sex\":\"F\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sex").value("F"))
                .andExpect(jsonPath("$.birthDate").value("1990-05-03"))
                .andExpect(jsonPath("$.companion").value("dog"));

        assertThat(darumaJdbc
                        .sql("SELECT companion, sex, birth_date::text AS birth_date FROM player_profile")
                        .query()
                        .singleRow())
                .containsEntry("companion", "dog")
                .containsEntry("sex", "F")
                .containsEntry("birth_date", "1990-05-03");
    }

    @Test
    void aBirthDateInTheFutureIsRefused() throws Exception {
        mockMvc.perform(put(ProfileRoutes.PROFILE)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"birthDate\":\"" + gameToday().plusDays(1) + "\"}"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.detail").value("Data de nascimento no futuro."));

        assertThat(count("player_profile")).isZero();
    }

    @Test
    void anUnknownSexIsRefused() throws Exception {
        mockMvc.perform(put(ProfileRoutes.PROFILE)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sex\":\"X\"}"))
                .andExpect(status().isBadRequest());

        assertThat(count("player_profile")).isZero();
    }
}
