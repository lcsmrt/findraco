package com.lcs.daruma.checkin;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.character.model.CheckinInput;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.checkin.controller.CheckinRoutes;
import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.model.StillAnswer;
import com.lcs.daruma.checkin.service.CheckinService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.MuscleGroup;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** The morning check-in: one effective record per game day, ratings from 1 to 7. */
class CheckinRecordIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-checkin";
    private static final ZoneId SAO_PAULO = PlayerZones.DEFAULT;

    @Autowired
    private CheckinService checkins;

    @Autowired
    private SleepService sleep;

    @Autowired
    private ObjectMapper objectMapper;

    private static PlayerRef ref() {
        return new PlayerRef(ISSUER, PLAYER);
    }

    private static Instant at(int day, int hour, int minute) {
        return ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, SAO_PAULO).toInstant();
    }

    private static RecordCheckinCommand command(LocalDate day, int fatigue, List<StillAnswer> answers, String key) {
        return new RecordCheckinCommand(day, 3, 2, fatigue, 5, answers, key, null, NightSource.MCP);
    }

    @Test
    void checkinStoredForGameDayAndSuperseded() {
        List<StillAnswer> chestNoLonger =
                List.of(new StillAnswer(ConditionCode.DOR_MUSCULAR, MuscleGroup.PEITO, false));

        // 03:59 on the 8th is still the game day of the 7th; 04:00 starts the 8th.
        checkins.record(ref(), command(null, 4, chestNoLonger, null), at(8, 3, 59));
        checkins.record(ref(), command(null, 4, List.of(), null), at(8, 4, 0));
        checkins.record(ref(), command(LocalDate.of(2026, 12, 7), 6, List.of(), null), at(8, 9, 0));

        long playerId = player(PLAYER);
        assertThat(checkins.checkinsOf(playerId))
                .containsExactly(
                        new CheckinInput(LocalDate.of(2026, 12, 7), 3, 2, 6, 5),
                        new CheckinInput(LocalDate.of(2026, 12, 8), 3, 2, 4, 5));
        assertThat(count("checkin_facts WHERE entry_key = '2026-12-07'")).isEqualTo(2);
        assertThat(darumaJdbc
                        .sql("SELECT day::text || ' ' || condition || ' ' || muscle_group || ' ' || still "
                                + "FROM condition_answers")
                        .query(String.class)
                        .list())
                .containsExactly("2026-12-07 DOR_MUSCULAR PEITO false");
        assertThatThrownBy(() ->
                        checkins.record(ref(), command(LocalDate.of(2026, 12, 9), 4, List.of(), null), at(8, 9, 0)))
                .isInstanceOf(FutureDayException.class);
    }

    @Test
    void ratingOutOfRangeIsRefusedWithField() throws Exception {
        for (String body : List.of(
                "{\"sleepQuality\":0,\"stress\":2,\"fatigue\":3,\"soreness\":4}",
                "{\"sleepQuality\":3,\"stress\":2,\"fatigue\":8,\"soreness\":4}")) {
            String field = body.contains("\"sleepQuality\":0") ? "sleepQuality" : "fatigue";
            mockMvc.perform(post(CheckinRoutes.CHECKIN)
                            .with(asPlayer(PLAYER))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                    .andExpect(jsonPath("$.errors[0].field").value(field));
        }

        assertThat(count("checkin_facts")).isZero();
    }

    private JsonNode postCheckin(int sleepQuality, LocalDate day, String key) throws Exception {
        return postCheckin(sleepQuality, day, key, 2, 3);
    }

    private JsonNode postCheckin(int sleepQuality, LocalDate day, String key, int stress, int fatigue)
            throws Exception {
        String body = "{\"day\":\"" + day + "\",\"sleepQuality\":" + sleepQuality + ",\"stress\":" + stress
                + ",\"fatigue\":" + fatigue + ",\"soreness\":4,\"idempotencyKey\":\"" + key + "\"}";
        return objectMapper.readTree(mockMvc.perform(post(CheckinRoutes.CHECKIN)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    private List<Integer> storedSleepQualities() {
        return darumaJdbc
                .sql("SELECT sleep_quality FROM checkin_facts ORDER BY day")
                .query(Integer.class)
                .list();
    }

    @Test
    void sleepQualityIsToldHighIsGoodAndStoredHooper() throws Exception {
        LocalDate today = gameToday();

        postCheckin(1, today.minusDays(2), "k-1");
        postCheckin(7, today.minusDays(1), "k-7");

        assertThat(storedSleepQualities()).containsExactly(7, 1);
    }

    @Test
    void aStoredRowIsReadOnTheHooperScale() throws Exception {
        LocalDate today = gameToday();
        for (int back = 1; back <= 7; back++) {
            sleep.record(
                    ref(),
                    new RecordSleepCommand(
                            today.minusDays(back),
                            LocalTime.of(23, 0),
                            LocalTime.of(5, 0),
                            3,
                            null,
                            null,
                            NightSource.MCP));
        }
        String notice = "Seu relato diverge do sono registrado; a Energia segue o sono medido.";
        JsonNode before =
                objectMapper.readTree(mockMvc.perform(get(CharacterRoutes.HOME).with(asPlayer(PLAYER)))
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        // A row stored as 1 (Hooper: muito bem) before the scale changed, written below the boundary.
        checkins.record(ref(), new RecordCheckinCommand(today, 1, 4, 4, 4, List.of(), null, null, NightSource.MCP));
        JsonNode after =
                objectMapper.readTree(mockMvc.perform(get(CharacterRoutes.HOME).with(asPlayer(PLAYER)))
                        .andReturn()
                        .getResponse()
                        .getContentAsString());

        assertThat(before.path("notice").isNull()).isTrue();
        assertThat(after.path("notice").asString()).isEqualTo(notice);
    }

    @Test
    void answerTellsTheStoredRatingBack() throws Exception {
        LocalDate day = gameToday().minusDays(1);

        JsonNode answer = postCheckin(6, day, "k-back");
        JsonNode replay = postCheckin(6, day, "k-back");

        assertThat(storedSleepQualities()).containsExactly(2);
        assertThat(answer.path("sleepQuality").asInt()).isEqualTo(6);
        assertThat(replay.path("sleepQuality").asInt()).isEqualTo(6);
    }

    @Test
    void answerCarriesFadigaAndEstresse() throws Exception {
        // Estresse 3 maps to 33 (Início hides it under 50) and a reported fatigue of 4 to 50, half of it counting on
        // the
        // first day: 25 (Início hides it under 40).
        JsonNode answer = postCheckin(5, gameToday(), "k-status", 3, 4);

        assertThat(answer.path("estresse").asInt()).isEqualTo(33);
        assertThat(answer.path("fadiga").asInt()).isEqualTo(25);
    }

    @Test
    void claudeRecordsACheckinWithAnAnswerAndARetryStoresOnce() throws Exception {
        Map<String, Object> arguments = Map.of(
                "qualidade_sono", 3,
                "estresse", 2,
                "fadiga", 4,
                "dor", 5,
                "ainda", List.of(Map.of("condicao", "dor_muscular", "grupo", "peito", "ativa", false)),
                "dia", "2026-11-20",
                "chave", "k-checkin");

        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("registrar_checkin", arguments);
        JsonNode retry = mcpClient(PLAYER, READ_WRITE).callJson("registrar_checkin", arguments);

        assertThat(reply.path("result").path("fatigue").asInt()).isEqualTo(4);
        assertThat(reply.path("narracao").asString())
                .isEqualTo("Check-in de 20/11 registrado: qualidade do sono 3 de 7 (7 é muito bem), estresse 2, "
                        + "fadiga 4, dor 5 (7 é o máximo).");
        assertThat(retry).isEqualTo(reply);
        assertThat(count("checkin_facts")).isOne();
        assertThat(count("condition_answers")).isOne();
    }
}
