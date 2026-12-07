package com.lcs.daruma.checkin;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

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
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.MuscleGroup;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

/** The morning check-in: one effective record per game day, ratings from 1 to 7. */
class CheckinRecordIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-checkin";
    private static final ZoneId SAO_PAULO = PlayerZones.DEFAULT;

    @Autowired
    private CheckinService checkins;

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
                .isEqualTo("Check-in de 20/11 registrado: sono 3, estresse 2, fadiga 4, dor 5 "
                        + "(1 é muito bem, 7 é péssimo).");
        assertThat(retry).isEqualTo(reply);
        assertThat(count("checkin_facts")).isOne();
        assertThat(count("condition_answers")).isOne();
    }
}
