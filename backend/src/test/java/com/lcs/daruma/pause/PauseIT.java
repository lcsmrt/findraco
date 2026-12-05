package com.lcs.daruma.pause;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.model.RecordNightCommand;
import com.lcs.daruma.night.service.NightService;
import com.lcs.daruma.pause.exception.PauseExceptions;
import com.lcs.daruma.pause.response.CancelPauseResponse;
import com.lcs.daruma.pause.response.PauseResponse;
import com.lcs.daruma.pause.service.PauseService;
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
import tools.jackson.databind.JsonNode;

/** Planning, listing and cancelling pauses: nights off by design. */
class PauseIT extends AbstractDarumaIT {

    private static final ZoneId SAO_PAULO = PlayerZones.DEFAULT;
    private static final PlayerRef REF = new PlayerRef(ISSUER, "player-pause");
    private static final LocalDate THURSDAY = LocalDate.of(2026, 11, 26);

    @Autowired
    private PauseService pauseService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private NightService nightService;

    @Autowired
    private Clock clock;

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(SAO_PAULO).toInstant();
    }

    @Test
    void plannedPauseMarksNightsPausa() throws Exception {
        LocalDate tomorrow =
                new NightClock(clock.instant(), SAO_PAULO).gameToday().plusDays(1);

        JsonNode reply = mcpClient("player-pause", READ_WRITE)
                .callJson(
                        "planejar_pausa",
                        Map.of(
                                "inicio",
                                tomorrow.toString(),
                                "fim",
                                tomorrow.plusDays(2).toString()));

        assertThat(reply.path("pausa").path("firstNight").asString()).isEqualTo(tomorrow.toString());
        assertThat(reply.path("narracao").asString()).contains("3 noites");
        assertThat(count("pauses")).isOne();

        // On a fixed instant: Thursday to Saturday read pausa, and the week's goal scales to round(5 * 4 / 7) = 3.
        Instant now = at("2026-11-24T12:00:00");
        pauseService.plan(REF, THURSDAY, THURSDAY.plusDays(2), now);
        var week = scoreService.sheet(REF, SAO_PAULO.getId(), now).score().week();
        assertThat(week.nights().stream().map(night -> night.state()).toList())
                .containsExactly(
                        NightState.SEM_REGISTRO,
                        NightState.SEM_REGISTRO,
                        NightState.SEM_REGISTRO,
                        NightState.PAUSA,
                        NightState.PAUSA,
                        NightState.PAUSA,
                        NightState.SEM_REGISTRO);
        assertThat(week.goal()).isEqualTo(3);
    }

    @Test
    void pauseStartingTodayIsRefused() throws Exception {
        LocalDate today = new NightClock(clock.instant(), SAO_PAULO).gameToday();

        JsonNode refused = mcpClient("player-pause", READ_WRITE)
                .callTool(
                        "planejar_pausa",
                        Map.of(
                                "inicio",
                                today.toString(),
                                "fim",
                                today.plusDays(3).toString()));
        assertThat(errorText(refused)).isEqualTo("Pausa precisa começar a partir de amanhã.");
        assertThat(count("pauses")).isZero();

        // The game's day turns at 04:00: at 03:59 on Tuesday it is still Monday, so Tuesday is tomorrow.
        LocalDate tuesday = LocalDate.of(2026, 11, 24);
        pauseService.plan(REF, tuesday, tuesday, at("2026-11-24T03:59:59"));
        PlayerRef other = new PlayerRef(ISSUER, "player-other");
        assertThatThrownBy(() -> pauseService.plan(other, tuesday, tuesday, at("2026-11-24T04:00:00")))
                .isInstanceOf(PauseExceptions.PauseStartsTooEarlyException.class)
                .hasMessage("Pausa precisa começar a partir de amanhã.");
    }

    @Test
    void anOverlappingPauseIsRefusedAndAnAdjacentOneIsNot() {
        Instant now = at("2026-11-24T12:00:00");
        pauseService.plan(REF, THURSDAY, THURSDAY.plusDays(4), now);

        for (LocalDate[] range : List.of(
                new LocalDate[] {THURSDAY.plusDays(4), THURSDAY.plusDays(6)},
                new LocalDate[] {THURSDAY.minusDays(1), THURSDAY},
                new LocalDate[] {THURSDAY.plusDays(1), THURSDAY.plusDays(2)})) {
            assertThatThrownBy(() -> pauseService.plan(REF, range[0], range[1], now))
                    .isInstanceOf(PauseExceptions.PauseOverlapsException.class)
                    .hasMessage("Já existe uma pausa nesses dias.");
        }
        pauseService.plan(REF, THURSDAY.plusDays(5), THURSDAY.plusDays(6), now);
        assertThat(count("pauses")).isEqualTo(2);
    }

    @Test
    void aPauseCannotEndBeforeItStarts() {
        assertThatThrownBy(() -> pauseService.plan(REF, THURSDAY.plusDays(2), THURSDAY, at("2026-11-24T12:00:00")))
                .isInstanceOf(PauseExceptions.PauseEndsBeforeItStartsException.class);
        assertThat(count("pauses")).isZero();
    }

    @Test
    void cancelRemovesFutureAndEndsStartedPause() {
        Instant planned = at("2026-11-20T12:00:00");
        PauseResponse future = pauseService.plan(REF, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 30), planned);
        PauseResponse started = pauseService.plan(REF, LocalDate.of(2026, 11, 23), LocalDate.of(2026, 12, 6), planned);

        // Wednesday 25th at 21:00 the current night is the 25th: the second pause started, the first did not.
        Instant now = at("2026-11-25T21:00:00");
        CancelPauseResponse removed = pauseService.cancel(REF, future.id(), now);
        CancelPauseResponse ended = pauseService.cancel(REF, started.id(), now);

        assertThat(removed.removed()).isTrue();
        assertThat(count("pauses WHERE id = " + future.id())).isZero();
        assertThat(ended.removed()).isFalse();
        assertThat(ended.lastNight()).isEqualTo(LocalDate.of(2026, 11, 25));
        assertThat(darumaJdbc
                        .sql("SELECT last_night FROM pauses WHERE id = :id")
                        .param("id", started.id())
                        .query(LocalDate.class)
                        .single())
                .isEqualTo(LocalDate.of(2026, 11, 25));
    }

    @Test
    void aLevelReachedThroughAPauseSurvivesCancellingIt() {
        for (int night = 0; night < 4; night++) {
            LocalDate date = LocalDate.of(2026, 11, 23).plusDays(night);
            nightService.record(
                    REF,
                    new RecordNightCommand(date, NightResult.FIZ, null, SAO_PAULO, NightSource.MCP),
                    at(date + "T21:00:00"));
        }
        Instant friday = at("2026-11-27T12:00:00");
        assertThat(scoreService.sheet(REF, SAO_PAULO.getId(), friday).score().level())
                .isEqualTo(1);

        // Two paused nights scale the goal to 4, which Mon-Thu already meet: +30 XP, 70 in all, level 2.
        PauseResponse planned = pauseService.plan(REF, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 29), friday);
        assertThat(scoreService.sheet(REF, SAO_PAULO.getId(), friday).score().level())
                .isEqualTo(2);

        // Cancelling takes the +30 back (40 XP), but the level reached is kept, on the sheet and in the floor.
        Instant later = at("2026-11-27T13:00:00");
        pauseService.cancel(REF, planned.id(), later);
        var after = scoreService.sheet(REF, SAO_PAULO.getId(), later).score();
        assertThat(after.xp()).isEqualTo(40);
        assertThat(after.level()).isEqualTo(2);
        assertThat(darumaJdbc
                        .sql("SELECT max_level FROM players")
                        .query(Integer.class)
                        .single())
                .isEqualTo(2);
    }

    @Test
    void cancellingAnUnknownOrForeignPauseIsNotFound() {
        PlayerRef other = new PlayerRef(ISSUER, "player-other");
        PauseResponse mine = pauseService.plan(REF, THURSDAY, THURSDAY, at("2026-11-24T12:00:00"));
        pauseService.plan(other, THURSDAY.plusDays(9), THURSDAY.plusDays(9), at("2026-11-24T12:00:00"));

        assertThatThrownBy(() -> pauseService.cancel(other, mine.id(), at("2026-11-24T12:00:00")))
                .isInstanceOf(PauseExceptions.PauseNotFoundException.class);
        assertThatThrownBy(() -> pauseService.cancel(REF, 987654L, at("2026-11-24T12:00:00")))
                .isInstanceOf(PauseExceptions.PauseNotFoundException.class);
        assertThat(count("pauses")).isEqualTo(2);
    }

    @Test
    void listarPausasShowsEveryPauseWithItsId() throws Exception {
        var claude = mcpClient("player-pause", READ_WRITE);
        LocalDate first = new NightClock(clock.instant(), SAO_PAULO).gameToday().plusDays(5);
        claude.callJson(
                "planejar_pausa",
                Map.of("inicio", first.toString(), "fim", first.plusDays(1).toString()));

        JsonNode listed = claude.callJson("listar_pausas", Map.of());
        long id = listed.path("pausas").get(0).path("id").asLong();

        assertThat(listed.path("pausas")).hasSize(1);
        assertThat(listed.path("narracao").asString()).contains("id " + id);
        JsonNode cancelled = claude.callJson("cancelar_pausa", Map.of("pausa_id", id));
        assertThat(cancelled.path("pausa").path("removed").asBoolean()).isTrue();
        assertThat(claude.callJson("listar_pausas", Map.of()).path("narracao").asString())
                .isEqualTo("Nenhuma pausa planejada.");
    }
}
