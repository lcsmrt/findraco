package com.lcs.daruma.night;

import static com.lcs.daruma.support.DarumaProblemMatchers.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.night.controller.NightRoutes;
import com.lcs.daruma.night.exception.NightExceptions;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.model.RecordNightCommand;
import com.lcs.daruma.night.response.RecordNightResponse;
import com.lcs.daruma.night.service.NightService;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.model.NightState;
import com.lcs.daruma.score.service.ScoreService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Recording a night: which night it is, what is refused, what is stored and what it earns. The rules are judged on
 * instants the test chooses (the service takes {@code now}); the REST tests run on the real clock and check only
 * what no instant can change. The week used is Monday 2026-11-23 to Sunday 2026-11-29; it closes on Monday 2026-11-30
 * at 23:59.
 */
class NightRecordIT extends AbstractDarumaIT {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    private static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 23);
    private static final String PLAYER = "player-record";
    private static final PlayerRef REF = new PlayerRef(ISSUER, PLAYER);

    @Autowired
    private NightService nightService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private Clock clock;

    @Autowired
    private ObjectMapper objectMapper;

    private static Instant at(String localDateTime, ZoneId zone) {
        return LocalDateTime.parse(localDateTime).atZone(zone).toInstant();
    }

    private static Instant at(String localDateTime) {
        return at(localDateTime, SAO_PAULO);
    }

    private static RecordNightCommand command(LocalDate night, NightResult result) {
        return new RecordNightCommand(night, result, null, SAO_PAULO, NightSource.MCP);
    }

    private static LocalDate night(int daysAfterMonday) {
        return MONDAY.plusDays(daysAfterMonday);
    }

    private RecordNightResponse record(PlayerRef who, RecordNightCommand command, Instant now) {
        return nightService.record(who, command, now);
    }

    private long rows(String where) {
        return count("night_facts " + where);
    }

    private CharacterSheet sheet(PlayerRef who, Instant now) {
        return scoreService.sheet(who, SAO_PAULO.getId(), now);
    }

    // ---- C1: what a record stores ----

    @Test
    void recordStoresAnImmutableFact() throws Exception {
        Instant before = Instant.now();

        JsonNode body = objectMapper.readTree(send(Map.of("result", "FIZ"), "America/Sao_Paulo")
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());

        assertThat(count("night_facts")).isEqualTo(1);
        Map<String, Object> row = darumaJdbc
                .sql("SELECT p.issuer, p.subject, f.night, f.result, f.recorded_at, f.time_zone, f.schema_version, "
                        + "f.rules_version, f.source, f.habit FROM night_facts f JOIN players p ON p.id = f.player_id")
                .query()
                .singleRow();
        assertThat(row.get("issuer")).isEqualTo(ISSUER);
        assertThat(row.get("subject")).isEqualTo(PLAYER);
        assertThat(row.get("night").toString()).isEqualTo(body.path("night").asString());
        assertThat(row.get("result")).isEqualTo("fiz");
        assertThat(row.get("habit")).isEqualTo("sleep");
        assertThat(row.get("time_zone")).isEqualTo("America/Sao_Paulo");
        assertThat(((Number) row.get("schema_version")).intValue()).isEqualTo(1);
        assertThat(((Number) row.get("rules_version")).intValue()).isEqualTo(1);
        assertThat(row.get("source")).isEqualTo("pwa");
        assertThat(((java.sql.Timestamp) row.get("recorded_at")).toInstant())
                .isBetween(before.minusSeconds(1), Instant.now().plusSeconds(1));
        assertThat(body.path("result").asString()).isEqualTo("FIZ");
        assertThat(body.path("xpGained").asInt()).isEqualTo(10);
        assertThat(body.path("character").path("xp").asInt()).isEqualTo(10);
        assertThat(body.path("character").path("rulesVersion").asInt()).isEqualTo(1);
    }

    @Test
    void withoutANightTheMostRecentStartedNightIsRecorded() throws Exception {
        NightClock now = new NightClock(clock.instant(), SAO_PAULO);

        JsonNode body = objectMapper.readTree(send(Map.of("result", "FALHEI"), "America/Sao_Paulo")
                .andReturn()
                .getResponse()
                .getContentAsString());

        // The instant may cross 20:00 while the test runs, so either side of it is the right night.
        assertThat(LocalDate.parse(body.path("night").asString()))
                .isBetween(now.currentNight(), now.currentNight().plusDays(1));
    }

    // ---- C3: a night that has not started ----

    @Test
    void notStartedNightIsRefused() throws Exception {
        LocalDate future = LocalDate.now(clock).plusDays(3);

        send(Map.of("result", "FIZ", "night", future.toString()), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "night-not-started"))
                .andExpect(jsonPath("$.detail").value("Essa noite ainda não começou."));
        assertThat(count("night_facts")).isZero();
        assertThat(count("players")).isZero();

        // Today before 20:00 is not started either; at 20:00 sharp it is.
        assertThatThrownBy(() -> record(REF, command(night(1), NightResult.FIZ), at("2026-11-24T19:59:59")))
                .isInstanceOf(NightExceptions.NightNotStartedException.class)
                .hasMessage("Essa noite ainda não começou.");
        assertThat(rows("")).isZero();
        record(REF, command(night(1), NightResult.FIZ), at("2026-11-24T20:00:00"));
        assertThat(rows("")).isOne();
    }

    // ---- C4: a correction supersedes and keeps both ----

    @Test
    void correctionSupersedesAndKeepsBoth() {
        record(REF, command(night(1), NightResult.FIZ), at("2026-11-24T21:00:00"));
        RecordNightResponse corrected = record(REF, command(night(1), NightResult.FALHEI), at("2026-11-24T22:00:00"));

        assertThat(rows("")).isEqualTo(2);
        assertThat(darumaJdbc
                        .sql("SELECT result FROM night_facts ORDER BY id")
                        .query(String.class)
                        .list())
                .containsExactly("fiz", "falhei");
        // The newer fact scores: the night reads falhei and the 10 XP of the first are gone.
        assertThat(corrected.xpGained()).isEqualTo(-10);
        assertThat(sheet(REF, at("2026-11-25T08:00:00"))
                        .score()
                        .week()
                        .nights()
                        .get(1)
                        .state())
                .isEqualTo(NightState.FALHEI);
    }

    // ---- C5: the folga deadline ----

    @Test
    void folgaAfterDeadlineIsRefused() {
        assertThatThrownBy(() -> record(REF, command(night(0), NightResult.FOLGA), at("2026-11-23T23:30:01")))
                .isInstanceOf(NightExceptions.FolgaTooLateException.class)
                .hasMessage("Folga só vale marcada até 23h30 da própria noite.");
        assertThat(rows("")).isZero();

        record(REF, command(night(0), NightResult.FOLGA), at("2026-11-23T23:30:00"));

        assertThat(rows("")).isOne();
    }

    @Test
    void aFolgaForAPastNightOfALaterDayIsRefusedThroughTheApi() throws Exception {
        LocalDate past = LocalDate.now(clock).minusDays(3);

        send(Map.of("result", "FOLGA", "night", past.toString()), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "folga-too-late"));
    }

    // ---- C7: one folga a week ----

    @Test
    void secondFolgaInAWeekIsRefused() {
        record(REF, command(night(0), NightResult.FOLGA), at("2026-11-23T21:00:00"));

        assertThatThrownBy(() -> record(REF, command(night(1), NightResult.FOLGA), at("2026-11-24T21:00:00")))
                .isInstanceOf(NightExceptions.FolgaAlreadyUsedException.class)
                .hasMessage("Já existe uma folga nesta semana.");
        // A folga planned ahead counts as the week's folga too.
        assertThatThrownBy(() -> record(REF, command(night(5), NightResult.FOLGA), at("2026-11-24T21:00:00")))
                .isInstanceOf(NightExceptions.FolgaAlreadyUsedException.class);
        assertThat(rows("WHERE night = '2026-11-24'")).isZero();

        // Marking the same night again is a correction, and the next week has its own folga.
        record(REF, command(night(0), NightResult.FOLGA), at("2026-11-23T22:00:00"));
        record(REF, command(night(7), NightResult.FOLGA), at("2026-11-30T21:00:00"));
        assertThat(rows("")).isEqualTo(3);
    }

    @Test
    void aFolgaMovedToAnotherNightOfTheWeekIsNotASecondFolga() {
        record(REF, command(night(0), NightResult.FOLGA), at("2026-11-23T21:00:00"));
        // The folga of Monday is withdrawn by recording the night as played, then Tuesday takes the week's folga.
        record(REF, command(night(0), NightResult.FIZ), at("2026-11-23T22:00:00"));

        record(REF, command(night(1), NightResult.FOLGA), at("2026-11-24T21:00:00"));

        assertThat(sheet(REF, at("2026-11-25T08:00:00"))
                        .score()
                        .week()
                        .nights()
                        .get(1)
                        .state())
                .isEqualTo(NightState.FOLGA);
    }

    // ---- C9 and C10: late records and the window ----

    @Test
    void lateRecordScoresLikeOnTime() {
        PlayerRef onTime = new PlayerRef(ISSUER, "player-on-time");
        PlayerRef late = new PlayerRef(ISSUER, "player-late");
        List<NightResult> week = List.of(
                NightResult.FIZ,
                NightResult.FIZ,
                NightResult.FIZ,
                NightResult.FIZ,
                NightResult.FIZ,
                NightResult.FALHEI,
                NightResult.FALHEI);
        for (int night = 0; night < 7; night++) {
            record(onTime, command(night(night), week.get(night)), at(MONDAY.plusDays(night) + "T21:00:00"));
            record(late, command(night(night), week.get(night)), at("2026-11-30T23:00:00"));
        }

        Instant later = at("2026-11-30T23:30:00");
        CharacterSheet onTimeSheet = sheet(onTime, later);
        CharacterSheet lateSheet = sheet(late, later);

        assertThat(lateSheet).isEqualTo(onTimeSheet);
        // Five fiz (50) and the weekly bonus (30): a late record loses nothing.
        assertThat(lateSheet.score().xp()).isEqualTo(80);
        assertThat(lateSheet.score().level()).isEqualTo(2);
    }

    @Test
    void recordAfterWindowIsRefused() {
        record(REF, command(night(6), NightResult.FIZ), at("2026-11-29T21:00:00"));

        // The week closes at 23:59 of the Monday after: until that minute a night can still be recorded or fixed.
        record(REF, command(night(5), NightResult.FIZ), at("2026-11-30T23:59:00"));
        record(REF, command(night(6), NightResult.FALHEI), at("2026-11-30T23:59:00"));
        assertThat(rows("")).isEqualTo(3);
        // The whole minute counts: 23:59:30 is accepted, and Tuesday's first instant is refused.
        record(REF, command(night(4), NightResult.FIZ), at("2026-11-30T23:59:30"));
        assertThat(rows("")).isEqualTo(4);

        assertThatThrownBy(() -> record(REF, command(night(4), NightResult.FALHEI), at("2026-12-01T00:00:00")))
                .isInstanceOf(NightExceptions.RecordWindowClosedException.class)
                .hasMessage("O prazo dessa noite acabou.");
        assertThatThrownBy(() -> record(REF, command(night(6), NightResult.FIZ), at("2026-12-01T00:00:00")))
                .isInstanceOf(NightExceptions.RecordWindowClosedException.class);
        assertThat(rows("")).isEqualTo(4);
        assertThat(sheet(REF, at("2026-12-01T08:00:00")).score().week().start()).isEqualTo(LocalDate.of(2026, 11, 30));
    }

    @Test
    void aClosedWeekIsRefusedThroughTheApi() throws Exception {
        LocalDate old = LocalDate.now(clock).minusDays(20);

        send(Map.of("result", "FIZ", "night", old.toString()), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "record-window-closed"))
                .andExpect(jsonPath("$.detail").value("O prazo dessa noite acabou."));
        assertThat(count("night_facts")).isZero();
    }

    // ---- C23: the level never falls ----

    @Test
    void correctionThatLowersXpKeepsTheLevel() {
        for (int night = 0; night < 5; night++) {
            record(REF, command(night(night), NightResult.FIZ), at(MONDAY.plusDays(night) + "T21:00:00"));
        }
        Instant saturday = at("2026-11-28T12:00:00");
        assertThat(sheet(REF, saturday).score().level()).isEqualTo(2);
        assertThat(sheet(REF, saturday).score().xp()).isEqualTo(80);

        for (int night = 1; night <= 3; night++) {
            record(REF, command(night(night), NightResult.FALHEI), at("2026-11-28T12:05:00"));
        }

        CharacterSheet after = sheet(REF, at("2026-11-28T12:10:00"));
        // Mon fiz (10), Fri fiz right after Thu's falhei (10 + 10 return bonus): 30 XP is level 1 by the curve.
        assertThat(after.score().xp()).isEqualTo(30);
        assertThat(after.score().level()).isEqualTo(2);
        assertThat(darumaJdbc
                        .sql("SELECT max_level FROM players")
                        .query(Integer.class)
                        .single())
                .isEqualTo(2);
    }

    // ---- C50: the zone of the fact ----

    @Test
    void nightIsJudgedInTheFactsZone() {
        // 23:00 on Monday in São Paulo is 11:00 on Tuesday in Tokyo.
        Instant saoPauloMonday2300 = at("2026-11-23T23:00:00");
        RecordNightCommand folgaInTokyo =
                new RecordNightCommand(MONDAY, NightResult.FOLGA, null, TOKYO, NightSource.MCP);

        // Judged in Tokyo, where Monday's 23:30 is long gone, a fresh folga is too late.
        PlayerRef tokyoPlayer = new PlayerRef(ISSUER, "player-tokyo");
        assertThatThrownBy(() -> record(tokyoPlayer, folgaInTokyo, saoPauloMonday2300))
                .isInstanceOf(NightExceptions.FolgaTooLateException.class);

        // A fact judged in São Paulo stays judged there when the caller travels: Monday's folga is still open.
        record(REF, command(night(0), NightResult.FOLGA), saoPauloMonday2300);
        record(REF, folgaInTokyo, at("2026-11-23T23:15:00"));
        assertThat(rows("WHERE night = '2026-11-23'")).isEqualTo(2);
        assertThat(darumaJdbc
                        .sql("SELECT time_zone FROM night_facts WHERE night = '2026-11-23' ORDER BY id")
                        .query(String.class)
                        .list())
                .containsExactly("America/Sao_Paulo", "Asia/Tokyo");

        // And the reverse: a fact judged in Tokyo is closed for a caller who is back in São Paulo.
        PlayerRef other = new PlayerRef(ISSUER, "player-back");
        record(
                other,
                new RecordNightCommand(MONDAY, NightResult.FOLGA, null, TOKYO, NightSource.MCP),
                at("2026-11-23T20:00:00", TOKYO));
        assertThatThrownBy(() -> record(other, command(night(0), NightResult.FOLGA), at("2026-11-23T23:45:00", TOKYO)))
                .isInstanceOf(NightExceptions.FolgaTooLateException.class);
    }

    // ---- C51: idempotency ----

    @Test
    void retryWithSameKeyStoresOneFact() throws Exception {
        RecordNightCommand command =
                new RecordNightCommand(MONDAY, NightResult.FIZ, "key-one", SAO_PAULO, NightSource.MCP);

        RecordNightResponse first = record(REF, command, at("2026-11-23T21:00:00"));
        RecordNightResponse retry = record(REF, command, at("2026-11-23T21:01:00"));

        assertThat(rows("")).isOne();
        assertThat(retry).isEqualTo(first);
        assertThat(first.xpGained()).isEqualTo(10);

        // Another key is another intent.
        record(
                REF,
                new RecordNightCommand(MONDAY.plusDays(1), NightResult.FIZ, "key-two", SAO_PAULO, NightSource.MCP),
                at("2026-11-24T21:00:00"));
        assertThat(rows("")).isEqualTo(2);

        // The same key through the API also answers the stored fact.
        Map<String, Object> body = Map.of("result", "FIZ", "idempotencyKey", "key-api");
        String firstBody =
                send(body, "America/Sao_Paulo").andReturn().getResponse().getContentAsString();
        String retryBody =
                send(body, "America/Sao_Paulo").andReturn().getResponse().getContentAsString();
        assertThat(retryBody).isEqualTo(firstBody);
        assertThat(rows("WHERE idempotency_key = 'key-api'")).isOne();
    }

    // ---- C53: a paused night ----

    @Test
    void recordOnPausedNightIsRefused() throws Exception {
        long id = player(PLAYER);
        pause(id, MONDAY.plusDays(1), MONDAY.plusDays(2));

        for (NightResult result : List.of(NightResult.FIZ, NightResult.FALHEI, NightResult.FOLGA)) {
            assertThatThrownBy(() -> record(REF, command(night(1), result), at("2026-11-24T21:00:00")))
                    .isInstanceOf(NightExceptions.NightPausedException.class)
                    .hasMessage("Essa noite está em pausa.");
        }
        assertThat(rows("")).isZero();

        LocalDate tomorrow = LocalDate.now(clock).plusDays(2);
        pause(id, tomorrow, tomorrow);
        send(Map.of("result", "FIZ", "night", tomorrow.toString()), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "night-paused"));
    }

    // ---- what the API refuses about the request itself ----

    @Test
    void aWithdrawnFolgaIsNotAResultAClientCanRecord() throws Exception {
        send(Map.of("result", "REMOVIDA"), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "result-not-recordable"))
                .andExpect(jsonPath("$.field").value("result"));
        assertThat(count("night_facts")).isZero();
    }

    @Test
    void aRequestWithoutAResultIsInvalid() throws Exception {
        send(Map.of("night", "2026-11-23"), "America/Sao_Paulo")
                .andExpect(problem(HttpStatus.UNPROCESSABLE_CONTENT, "validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("result"));
    }

    @Test
    void theStoredZoneFollowsTheCaller() throws Exception {
        send(Map.of("result", "FIZ"), "Asia/Tokyo").andExpect(status().isOk());

        assertThat(darumaJdbc
                        .sql("SELECT time_zone FROM players")
                        .query(String.class)
                        .single())
                .isEqualTo("Asia/Tokyo");
        assertThat(PlayerZones.parse("Asia/Tokyo")).contains(TOKYO);
    }

    private ResultActions send(Map<String, Object> body, String zone) throws Exception {
        return mockMvc.perform(post(NightRoutes.NIGHT)
                .with(asPlayer(PLAYER))
                .header(PlayerZones.HEADER, zone)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }
}
