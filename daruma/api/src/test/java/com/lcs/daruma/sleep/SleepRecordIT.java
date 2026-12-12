package com.lcs.daruma.sleep;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.controller.SleepRoutes;
import com.lcs.daruma.sleep.exception.SleepExceptions;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.sleep.response.SleepWeekResponse;
import com.lcs.daruma.sleep.service.SleepFeedbackService;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

/** Recording a night: what is stored, what is refused and what the reply scores. */
class SleepRecordIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-sleep";
    private static final ZoneId SAO_PAULO = PlayerZones.DEFAULT;
    private static final Instant MORNING =
            ZonedDateTime.of(2026, 12, 7, 10, 0, 0, 0, SAO_PAULO).toInstant();

    @Autowired
    private SleepService sleep;

    @Autowired
    private ProfileService profiles;

    @Autowired
    private SleepFeedbackService feedback;

    private static PlayerRef ref(String subject) {
        return new PlayerRef(ISSUER, subject);
    }

    private static RecordSleepCommand command(LocalDate night, String slept, String woke, String key, ZoneId zone) {
        return new RecordSleepCommand(
                night, LocalTime.parse(slept), LocalTime.parse(woke), 4, key, zone, NightSource.MCP);
    }

    private static RecordSleepCommand command(LocalDate night, String slept, String woke) {
        return command(night, slept, woke, null, null);
    }

    @Test
    void recordStoresOneImmutableNightFact() throws Exception {
        mockMvc.perform(post(SleepRoutes.SLEEP)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"night\":\"2026-01-10\",\"slept\":\"23:40\",\"woke\":\"07:10\",\"wakeFeeling\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.night").value("2026-01-10"))
                .andExpect(jsonPath("$.durationMinutes").value(450))
                .andExpect(jsonPath("$.points.duration").value(true))
                .andExpect(jsonPath("$.points.timing").value(true))
                .andExpect(jsonPath("$.points.total").value(2))
                .andExpect(jsonPath("$.good").value(true))
                .andExpect(jsonPath("$.regularityNote").value("sem dados de regularidade"));

        Map<String, Object> row = darumaJdbc
                .sql("SELECT night::text AS night, entry_key, "
                        + "to_char(slept_at AT TIME ZONE 'America/Sao_Paulo', 'YYYY-MM-DD HH24:MI') AS slept, "
                        + "to_char(woke_at AT TIME ZONE 'America/Sao_Paulo', 'YYYY-MM-DD HH24:MI') AS woke, "
                        + "wake_feeling::int AS feeling, time_zone, source, rules_version, schema_version::int AS "
                        + "schema_version, recorded_at IS NOT NULL AS stamped FROM sleep_facts")
                .query()
                .singleRow();
        assertThat(row)
                .containsEntry("night", "2026-01-10")
                .containsEntry("entry_key", "2026-01-10")
                .containsEntry("slept", "2026-01-10 23:40")
                .containsEntry("woke", "2026-01-11 07:10")
                .containsEntry("feeling", 4)
                .containsEntry("time_zone", "America/Sao_Paulo")
                .containsEntry("source", "pwa")
                .containsEntry("rules_version", 9)
                .containsEntry("schema_version", 1)
                .containsEntry("stamped", true);
    }

    @Test
    void recordsANightWithoutWakeFeeling() throws Exception {
        mockMvc.perform(post(SleepRoutes.SLEEP)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"night\":\"2026-01-10\",\"slept\":\"23:40\",\"woke\":\"07:10\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.night").value("2026-01-10"))
                .andExpect(jsonPath("$.durationMinutes").value(450))
                .andExpect(jsonPath("$.good").value(true));

        assertThat(count("sleep_facts WHERE wake_feeling IS NULL")).isOne();
    }

    @Test
    void unfinishedNightIsRefusedAndStoresNothing() throws Exception {
        LocalDate tonight = LocalDate.now(SAO_PAULO);

        mockMvc.perform(post(SleepRoutes.SLEEP)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"night\":\"" + tonight + "\",\"slept\":\"23:00\",\"woke\":\"07:00\","
                                + "\"wakeFeeling\":3}"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "night-not-finished"))
                .andExpect(jsonPath("$.detail").value("Essa noite ainda não terminou."));

        assertThat(count("sleep_facts")).isZero();
    }

    @Test
    void sleepOutsideThirtyMinutesToSixteenHoursIsRefused() throws Exception {
        String message = "Horários inválidos: a noite precisa durar entre 30 min e 16 h.";
        LocalDate night = LocalDate.of(2026, 12, 1);

        assertThatThrownBy(() -> sleep.record(ref(PLAYER), command(night, "23:00", "23:29"), MORNING))
                .isInstanceOf(SleepExceptions.InvalidSleepTimesException.class)
                .hasMessage(message);
        assertThatThrownBy(() -> sleep.record(ref(PLAYER), command(night, "12:00", "04:01"), MORNING))
                .isInstanceOf(SleepExceptions.InvalidSleepTimesException.class)
                .hasMessage(message);
        assertThat(count("sleep_facts")).isZero();

        assertThat(sleep.record(ref(PLAYER), command(night, "23:00", "23:30"), MORNING)
                        .durationMinutes())
                .isEqualTo(30);
        assertThat(sleep.record(ref(PLAYER), command(night.plusDays(1), "12:00", "04:00"), MORNING)
                        .durationMinutes())
                .isEqualTo(960);
        assertThat(count("sleep_facts")).isEqualTo(2);

        mockMvc.perform(post(SleepRoutes.SLEEP)
                        .with(asPlayer(PLAYER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"night\":\"2026-01-10\",\"slept\":\"23:00\",\"woke\":\"23:29\",\"wakeFeeling\":3}"))
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "invalid-sleep-times"));
    }

    @Test
    void correctionScoresNewestAndKeepsBoth() {
        LocalDate night = LocalDate.of(2026, 12, 1);

        SleepRecordedResponse first = sleep.record(ref(PLAYER), command(night, "23:00", "05:00"), MORNING);
        SleepRecordedResponse corrected =
                sleep.record(ref(PLAYER), command(night, "23:00", "07:30"), MORNING.plusSeconds(3600));

        assertThat(first.points().total()).isEqualTo(1);
        assertThat(first.good()).isFalse();
        assertThat(corrected.points().total()).isEqualTo(2);
        assertThat(corrected.good()).isTrue();
        assertThat(count("sleep_facts")).isEqualTo(2);
        assertThat(sleep.nightsOf(player(PLAYER)))
                .singleElement()
                .satisfies(effective -> assertThat(effective.wokeAt())
                        .isEqualTo(ZonedDateTime.of(2026, 12, 2, 7, 30, 0, 0, SAO_PAULO)
                                .toInstant()));
    }

    @Test
    void twoFactsOfTheSameNightAtTheSameInstantFallToTheHigherId() {
        LocalDate night = LocalDate.of(2026, 12, 1);

        sleep.record(ref(PLAYER), command(night, "23:00", "05:00"), MORNING);
        SleepRecordedResponse second = sleep.record(ref(PLAYER), command(night, "23:00", "07:30"), MORNING);

        assertThat(second.points().total()).isEqualTo(2);
        assertThat(count("sleep_facts")).isEqualTo(2);
        assertThat(sleep.nightsOf(player(PLAYER)))
                .singleElement()
                .satisfies(effective -> assertThat(effective.wokeAt())
                        .isEqualTo(ZonedDateTime.of(2026, 12, 2, 7, 30, 0, 0, SAO_PAULO)
                                .toInstant()));
    }

    @Test
    void oldNightScoresLikeNextMorning() {
        Instant sixtyDaysLater = MORNING.plusSeconds(60L * 24 * 3600);
        SleepRecordedResponse nextMorning = null;
        SleepRecordedResponse muchLater = null;
        for (int day = 1; day <= 6; day++) {
            LocalDate night = LocalDate.of(2026, 12, day);
            String woke = "07:%02d".formatted(30 + day);
            Instant theNextMorning =
                    ZonedDateTime.of(2026, 12, day + 1, 10, 0, 0, 0, SAO_PAULO).toInstant();
            nextMorning = sleep.record(ref("player-prompt"), command(night, "23:30", woke), theNextMorning);
            muchLater = sleep.record(ref("player-late"), command(night, "23:30", woke), sixtyDaysLater);
        }

        assertThat(muchLater).isEqualTo(nextMorning);
        assertThat(muchLater.points().total()).isEqualTo(3);
        assertThat(muchLater.points().regularity()).isTrue();
        assertThat(muchLater.sri()).isNotNull().isGreaterThanOrEqualTo(86.0);
    }

    @Test
    void replyCarriesWakeDriftAgainstTheWeekdayTarget() {
        profiles.setTargets(
                ref(PLAYER),
                new TargetsCommand(
                        LocalDate.of(2026, 11, 30), null, null, Map.of(DayOfWeek.MONDAY, LocalTime.of(7, 0))),
                null,
                MORNING);

        // The night of Sunday 6th ends on Monday 7th, which has a target of 07:00.
        SleepRecordedResponse monday =
                sleep.record(ref(PLAYER), command(LocalDate.of(2026, 12, 6), "23:30", "07:40"), MORNING);
        // The night of Monday 30th ends on Tuesday: no target.
        SleepRecordedResponse tuesday = sleep.record(
                ref(PLAYER), command(LocalDate.of(2026, 12, 7), "23:30", "07:40"), MORNING.plusSeconds(86400));
        SleepRecordedResponse noTargets = sleep.record(
                ref("player-without-targets"), command(LocalDate.of(2026, 12, 6), "23:30", "07:40"), MORNING);

        assertThat(monday.wakeDriftMinutes()).isEqualTo(40);
        assertThat(tuesday.wakeDriftMinutes()).isNull();
        assertThat(noTargets.wakeDriftMinutes()).isNull();
    }

    @Test
    void retryWithSameKeyStoresOneFact() {
        LocalDate night = LocalDate.of(2026, 12, 1);

        SleepRecordedResponse first =
                sleep.record(ref(PLAYER), command(night, "23:00", "07:00", "key-1", null), MORNING);
        SleepRecordedResponse retry =
                sleep.record(ref(PLAYER), command(night, "22:00", "05:00", "key-1", null), MORNING.plusSeconds(60));

        assertThat(retry).isEqualTo(first);
        assertThat(count("sleep_facts")).isOne();

        // The replay through the feedback service writes nothing and answers Energia before = after.
        SleepRecordedResponse replayed =
                feedback.recordNight(ref(PLAYER), command(night, "21:00", "04:00", "key-1", null), MORNING);
        assertThat(count("sleep_facts")).isOne();
        assertThat(replayed.energiaBefore()).isNotNull().isEqualTo(replayed.energiaAfter());
        assertThat(replayed.durationMinutes()).isEqualTo(first.durationMinutes());
    }

    @Test
    void answerCarriesEnergiaShortfallAndSleepWeek() {
        // Six nights of 7 h 30 from Sunday 11-29, then Saturday's night of 7 h 15.
        for (int day = 0; day < 6; day++) {
            sleep.record(ref(PLAYER), command(LocalDate.of(2026, 11, 29).plusDays(day), "23:00", "06:30"), MORNING);
        }

        SleepRecordedResponse answer =
                feedback.recordNight(ref(PLAYER), command(LocalDate.of(2026, 12, 5), "23:00", "06:15"), MORNING);

        assertThat(answer.energiaBefore()).isEqualTo(100);
        assertThat(answer.energiaAfter()).isEqualTo(98);
        assertThat(answer.shortfallMinutes()).isEqualTo(15);
        assertThat(answer.sleepWeek()).isEqualTo(new SleepWeekResponse(LocalDate.of(2026, 11, 29), 7, 5, true));
        // A full night has no shortfall.
        assertThat(feedback.recordNight(ref(PLAYER), command(LocalDate.of(2026, 12, 5), "23:00", "06:30"), MORNING)
                        .shortfallMinutes())
                .isZero();
    }

    @Test
    void nightJudgedInTheFactsZone() {
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        LocalDate night = LocalDate.of(2026, 12, 6);

        // 23:00 to 07:00 in Tokyo: the midpoint is 03:00 there, but 15:00 in Sao Paulo.
        SleepRecordedResponse inTokyo =
                sleep.record(ref(PLAYER), command(night, "23:00", "07:00", "tokyo", tokyo), MORNING);
        sleep.record(ref(PLAYER), command(night.minusDays(3), "23:00", "07:00", null, SAO_PAULO), MORNING);
        SleepRecordedResponse retriedFromHome =
                sleep.record(ref(PLAYER), command(night, "23:00", "07:00", "tokyo", SAO_PAULO), MORNING);

        assertThat(inTokyo.points().timing()).isTrue();
        assertThat(inTokyo.good()).isTrue();
        assertThat(retriedFromHome).isEqualTo(inTokyo);
        assertThat(darumaJdbc
                        .sql("SELECT time_zone FROM sleep_facts WHERE idempotency_key = 'tokyo'")
                        .query(String.class)
                        .single())
                .isEqualTo("Asia/Tokyo");
    }

    @Test
    void claudeRecordsANightAndReadsTheNarration() throws Exception {
        Map<String, Object> arguments = Map.of(
                "noite", "2026-01-10",
                "dormiu", "23:40",
                "acordou", "07:10",
                "chave", "0b6f0c1e-4f0e-4c5e-9d34-6f3c2d0f6a11");

        JsonNode reply = mcpClient(PLAYER, READ_WRITE).callJson("registrar_noite", arguments);
        JsonNode retry = mcpClient(PLAYER, READ_WRITE).callJson("registrar_noite", arguments);
        JsonNode oldShape = mcpClient(PLAYER, READ_WRITE).callTool("registrar_noite", Map.of("resultado", "fiz"));

        assertThat(reply.path("result").path("durationMinutes").asInt()).isEqualTo(450);
        assertThat(reply.path("result").path("good").asBoolean()).isTrue();
        assertThat(reply.path("narracao").asString())
                .isEqualTo("Noite de 10/01 registrada: 7h30 de sono, 2 de 3 pontos (duração, horário), noite boa; "
                        + "sem dados de regularidade.");
        assertThat(retry).isEqualTo(reply);
        assertThat(count("sleep_facts WHERE source = 'mcp'")).isOne();
        assertThat(errorText(oldShape)).contains("dormiu");
    }
}
