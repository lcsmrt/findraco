package com.lcs.daruma.profile;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.profile.controller.ProfileRoutes;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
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
                        Map.of("kg", 84.0, "dia", today.minusDays(1).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_peso",
                        Map.of("kg", 82.5, "dia", today.minusDays(1).toString()));
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_peso",
                        Map.of("kg", 90.0, "dia", today.minusDays(6).toString()));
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
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "registrar_vo2max",
                        Map.of(
                                "fonte",
                                "relogio",
                                "valor",
                                40.0,
                                "dia",
                                today.minusDays(9).toString()));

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

    private ResultActions putTargets(String json) throws Exception {
        return mockMvc.perform(put(ProfileRoutes.TARGETS)
                .with(asPlayer(PLAYER))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private List<Map<String, Object>> settingsRows() {
        return darumaJdbc
                .sql("SELECT effective_from::text AS effective_from, training_per_week::text AS training, "
                        + "reading_days_per_week::text AS reading, wake_mon::text AS wake_mon, "
                        + "wake_tue::text AS wake_tue, wake_wed::text AS wake_wed "
                        + "FROM player_settings ORDER BY effective_from")
                .query()
                .listOfRows();
    }

    @Test
    void putTargetsStoresARowFromMondayCopyingTheRest() throws Exception {
        LocalDate monday = NightClock.weekOf(gameToday());
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "treinos_semana",
                                4,
                                "dias_leitura_semana",
                                6,
                                "despertar",
                                Map.of("seg", "07:00"),
                                "a_partir_de",
                                monday.minusDays(14).toString()));

        putTargets("{\"trainingPerWeek\":5}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.effectiveFrom").value(monday.toString()))
                .andExpect(jsonPath("$.trainingPerWeek").value(5))
                .andExpect(jsonPath("$.readingDaysPerWeek").value(6));

        List<Map<String, Object>> rows = settingsRows();
        assertThat(rows).hasSize(2);
        assertThat(rows.get(0))
                .containsEntry("effective_from", monday.minusDays(14).toString())
                .containsEntry("training", "4");
        assertThat(rows.get(1))
                .containsEntry("effective_from", monday.toString())
                .containsEntry("training", "5")
                .containsEntry("reading", "6")
                .containsEntry("wake_mon", "07:00:00");
    }

    @Test
    void targetsOutOfRangeAreRefused() throws Exception {
        for (String body : List.of(
                "{\"trainingPerWeek\":0}",
                "{\"trainingPerWeek\":8}",
                "{\"readingDaysPerWeek\":0}",
                "{\"readingDaysPerWeek\":8}")) {
            putTargets(body).andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        }

        assertThat(count("player_settings")).isZero();
    }

    @Test
    void aNullWakeTimeClearsThatDay() throws Exception {
        LocalDate monday = NightClock.weekOf(gameToday());
        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "configurar_metas",
                        Map.of(
                                "despertar",
                                Map.of("seg", "07:00", "ter", "06:00"),
                                "a_partir_de",
                                monday.minusDays(7).toString()));

        putTargets("{\"wake\":{\"MONDAY\":null,\"WEDNESDAY\":\"06:45\"}}").andExpect(status().isOk());

        Map<String, Object> newest = settingsRows().getLast();
        assertThat(newest)
                .containsEntry("wake_mon", null)
                .containsEntry("wake_tue", "06:00:00")
                .containsEntry("wake_wed", "06:45:00");
    }

    private ResultActions postWeight(String json) throws Exception {
        return mockMvc.perform(post(ProfileRoutes.WEIGHT)
                .with(asPlayer(PLAYER))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void weightIsStoredForTodayFromThePwa() throws Exception {
        LocalDate today = gameToday();

        postWeight("{\"kg\":82.5}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day").value(today.toString()))
                .andExpect(jsonPath("$.kg").value(82.5));

        assertThat(darumaJdbc
                        .sql("SELECT day::text AS day, kg::text AS kg, source FROM bodyweight_facts")
                        .query()
                        .singleRow())
                .containsEntry("day", today.toString())
                .containsEntry("kg", "82.50")
                .containsEntry("source", "pwa");
    }

    @Test
    void weightOutsideTheRangeIsRefused() throws Exception {
        for (String body : List.of("{\"kg\":29}", "{\"kg\":301}")) {
            postWeight(body)
                    .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                    .andExpect(jsonPath("$.detail").value("Peso inválido: use de 30 a 300 kg."));
        }
        assertThat(count("bodyweight_facts")).isZero();

        postWeight("{\"kg\":30}").andExpect(status().isOk());
        postWeight("{\"kg\":300}").andExpect(status().isOk());
        assertThat(count("bodyweight_facts")).isEqualTo(2);
    }

    @Test
    void weightOfAFutureDayIsRefused() throws Exception {
        postWeight("{\"kg\":80,\"day\":\"" + gameToday().plusDays(1) + "\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Esse dia ainda não chegou."));

        assertThat(count("bodyweight_facts")).isZero();
    }

    @Test
    void aReadOnlyTokenCannotWrite() throws Exception {
        String readOnly = "Bearer " + apiToken(PLAYER, List.of("daruma.read"));
        Map<String, String> writes = Map.of(
                ProfileRoutes.PROFILE, "{\"sex\":\"M\"}",
                ProfileRoutes.TARGETS, "{\"trainingPerWeek\":4}",
                ProfileRoutes.WEIGHT, "{\"kg\":80}",
                ProfileRoutes.VO2MAX, "{\"source\":\"lab\",\"value\":48}");

        for (Map.Entry<String, String> write : writes.entrySet()) {
            var request = write.getKey().equals(ProfileRoutes.WEIGHT)
                            || write.getKey().equals(ProfileRoutes.VO2MAX)
                    ? post(write.getKey())
                    : put(write.getKey());
            mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, readOnly)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(write.getValue()))
                    .andExpect(status().isForbidden());
        }

        assertThat(count("player_profile")
                        + count("player_settings")
                        + count("bodyweight_facts")
                        + count("vo2max_facts"))
                .isZero();
    }

    private ResultActions postVo2max(String json) throws Exception {
        return mockMvc.perform(post(ProfileRoutes.VO2MAX)
                .with(asPlayer(PLAYER))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void vo2maxLabStoresTheValue() throws Exception {
        postVo2max("{\"source\":\"lab\",\"value\":48.2}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.day").value(gameToday().toString()))
                .andExpect(jsonPath("$.value").value(48.2))
                .andExpect(jsonPath("$.source").value("lab"));

        assertThat(darumaJdbc
                        .sql("SELECT value::text AS value, source_kind, source, cooper_distance_m::text AS distance "
                                + "FROM vo2max_facts")
                        .query()
                        .singleRow())
                .containsEntry("value", "48.2")
                .containsEntry("source_kind", "lab")
                .containsEntry("source", "pwa")
                .containsEntry("distance", null);
    }

    @Test
    void cooperDistanceIsConverted() throws Exception {
        postVo2max("{\"source\":\"cooper\",\"cooperDistanceMeters\":2800}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(51.3))
                .andExpect(jsonPath("$.source").value("cooper"))
                .andExpect(jsonPath("$.cooperDistanceMeters").value(2800));

        assertThat(darumaJdbc
                        .sql("SELECT value::text AS value, cooper_distance_m::text AS distance FROM vo2max_facts")
                        .query()
                        .singleRow())
                .containsEntry("value", "51.3")
                .containsEntry("distance", "2800");
    }

    @Test
    void vo2maxRefusalsStoreNothing() throws Exception {
        for (String body : List.of(
                "{\"source\":\"cooper\"}",
                "{\"source\":\"cooper\",\"cooperDistanceMeters\":499}",
                "{\"source\":\"cooper\",\"cooperDistanceMeters\":5001}",
                "{\"source\":\"lab\"}",
                "{\"source\":\"lab\",\"value\":9}",
                "{\"source\":\"watch\",\"value\":91}",
                "{\"source\":\"treadmill\",\"value\":48}")) {
            postVo2max(body).andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"));
        }

        assertThat(count("vo2max_facts")).isZero();
    }
}
