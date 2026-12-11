package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lcs.daruma.character.controller.CharacterRoutes;
import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.service.CheckinService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.DayPlanEntry;
import com.lcs.daruma.training.model.RoutineEntry;
import com.lcs.daruma.training.service.TrainingConfigService;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Início: what the first screen shows, read from the facts, and a read never writes. The clock is pinned to a Monday
 * (game day 2026-12-07), so what the week rules judge never depends on the weekday the suite runs on.
 */
@Import(HomeIT.FixedClockConfig.class)
class HomeIT extends AbstractDarumaIT {

    /** Monday 2026-12-07 15:00 UTC, 12:00 in the default zone. */
    private static final Instant NOW = Instant.parse("2026-12-07T15:00:00Z");

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    private static final String PLAYER = "player-home";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SleepService sleep;

    @Autowired
    private CheckinService checkins;

    @Autowired
    private ProfileService profiles;

    @Autowired
    private TrainingConfigService training;

    private JsonNode home(String player) throws Exception {
        return objectMapper.readTree(mockMvc.perform(get(CharacterRoutes.HOME).with(asPlayer(player)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    }

    @Test
    void homeAlwaysCarriesEnergiaAndMaturity() throws Exception {
        PlayerRef ref = new PlayerRef(ISSUER, PLAYER);
        for (int back = 1; back <= 7; back++) {
            sleep.record(
                    ref,
                    new RecordSleepCommand(
                            gameToday().minusDays(back),
                            LocalTime.of(23, 0),
                            LocalTime.of(5, 0),
                            3,
                            null,
                            null,
                            NightSource.MCP));
        }

        JsonNode quiet = home(PLAYER);

        // Seven nights of 6 h: 100 - 8 x 10.5 h of debt = 16, whatever the day.
        assertThat(quiet.path("rulesVersion").asInt()).isEqualTo(7);
        assertThat(quiet.path("energia").path("value").asInt()).isEqualTo(16);
        assertThat(quiet.path("energia").path("band").asString()).isEqualTo("baixa");
        assertThat(quiet.path("energia").path("reason").asString()).isNotBlank();
        // No 6 h night is good (duration is the floor): no repetition of Sono, so no point of maturity.
        assertThat(quiet.path("saude").isMissingNode()).isTrue();
        assertThat(quiet.path("maturity").get(0).path("habit").asString()).isEqualTo("sleep");
        assertThat(quiet.path("maturity").get(0).path("score").asInt()).isZero();
        assertThat(quiet.path("canAddFocus").asBoolean()).isTrue();
        assertThat(quiet.path("companion").path("animal").asString()).isEqualTo("cat");
        assertThat(quiet.path("companion").path("mood").asString()).isEqualTo("cansado");
        assertThat(quiet.path("fadiga").isNull()).isTrue();
        assertThat(quiet.path("estresse").isNull()).isTrue();
        // 6 h misses the duration point; a 02:00 midpoint and seven identical nights earn timing and regularity.
        assertThat(quiet.path("today").path("night").path("points").asInt()).isEqualTo(2);

        checkins.record(ref, new RecordCheckinCommand(gameToday(), 4, 7, 6, 2, List.of(), null, null, NightSource.MCP));
        JsonNode reported = home(PLAYER);

        assertThat(reported.path("energia").path("value").asInt()).isEqualTo(16);
        assertThat(reported.path("fadiga").path("value").isInt()).isTrue();
        assertThat(reported.path("estresse").path("value").asInt()).isEqualTo(100);
        assertThat(reported.path("today").path("checkin").path("day").asString())
                .isEqualTo(gameToday().toString());
    }

    private void recordNight(PlayerRef ref, int daysBack, LocalTime slept, LocalTime woke) {
        sleep.record(
                ref,
                new RecordSleepCommand(gameToday().minusDays(daysBack), slept, woke, 3, null, null, NightSource.MCP));
    }

    private String energiaReason(String player, int... daysBackOfSixHourNights) throws Exception {
        PlayerRef ref = new PlayerRef(ISSUER, player);
        for (int daysBack : daysBackOfSixHourNights) {
            recordNight(ref, daysBack, LocalTime.of(23, 0), LocalTime.of(5, 0));
        }
        return home(player).path("energia").path("reason").asString();
    }

    @Test
    void energiaReasonNamesNightsCountedByTheMean() throws Exception {
        // Nights 1 and 4 days back are recorded (6 h, 1.5 h of debt each); the two between them cost the mean.
        assertThat(energiaReason("player-mean-two", 1, 4))
                .isEqualTo("Faltaram 6 h de sono nas últimas 7 noites. "
                        + "(2 noites sem registro contadas pela sua média)");
        // Nights 1 and 3 days back: one unrecorded night between them.
        assertThat(energiaReason("player-mean-one", 1, 3))
                .isEqualTo("Faltaram 4 h 30 de sono nas últimas 7 noites. "
                        + "(1 noite sem registro contada pela sua média)");
    }

    @Test
    void energiaReasonWritesHoursAndMinutes() throws Exception {
        PlayerRef ref = new PlayerRef(ISSUER, "player-hm");
        // 23:00 to 04:06 is 5 h 06, 2 h 24 short of 7 h 30.
        recordNight(ref, 1, LocalTime.of(23, 0), LocalTime.of(4, 6));

        assertThat(home("player-hm").path("energia").path("reason").asString())
                .isEqualTo("Faltaram 2 h 24 de sono nas últimas 7 noites.");
    }

    @Test
    void todayCarriesWhatTheFormsAndRowsNeed() throws Exception {
        String player = "player-today";
        PlayerRef ref = new PlayerRef(ISSUER, player);
        JsonNode nobody = home("player-today-nobody").path("today");
        assertThat(nobody.path("expectedNight").asString()).isEqualTo("2026-12-06");
        assertThat(nobody.path("anyNight").asBoolean()).isFalse();

        recordNight(ref, 3, LocalTime.of(22, 40), LocalTime.of(6, 30));
        JsonNode missing = home(player).path("today");
        assertThat(missing.path("anyNight").asBoolean()).isTrue();
        assertThat(missing.path("night").isNull()).isTrue();
        // The latest recorded night began at 22:40, whichever night is expected.
        assertThat(missing.path("lastSleptAt").asString()).isEqualTo("22:40");

        recordNight(ref, 1, LocalTime.of(23, 0), LocalTime.of(6, 45));
        profiles.setTargets(
                ref, new TargetsCommand(null, null, null, Map.of(DayOfWeek.MONDAY, LocalTime.of(7, 0))), null, NOW);
        training.saveRoutine(ref, "A", "Empurrar", List.of(new RoutineEntry("Supino reto com barra", 3, 8)));
        training.planWeek(ref, List.of(new DayPlanEntry(gameToday(), "A")));
        checkins.record(ref, new RecordCheckinCommand(gameToday(), 1, 4, 4, 4, List.of(), null, null, NightSource.MCP));
        JsonNode home = home(player);
        JsonNode today = home.path("today");

        assertThat(home.path("gameDay").asString()).isEqualTo("2026-12-07");
        assertThat(today.path("expectedNight").asString()).isEqualTo("2026-12-06");
        assertThat(today.path("night").path("night").asString()).isEqualTo("2026-12-06");
        assertThat(today.path("night").path("sleptAt").asString()).isEqualTo("23:00");
        assertThat(today.path("night").path("wokeAt").asString()).isEqualTo("06:45");
        assertThat(today.path("night").path("wakeFeeling").asInt()).isEqualTo(3);
        assertThat(today.path("lastSleptAt").asString()).isEqualTo("23:00");
        assertThat(today.path("wakeTarget").asString()).isEqualTo("07:00");
        // A row stored as 1 (Hooper: muito bem) is answered as 7.
        assertThat(today.path("checkin").path("sleepQuality").asInt()).isEqualTo(7);
        assertThat(today.path("routine").path("code").asString()).isEqualTo("A");
        assertThat(today.path("routine").path("name").asString()).isEqualTo("Empurrar");
        assertThat(home.path("habits").valueStream().map(h -> h.path("name").asString()))
                .containsExactly("Sono", "Treino", "Leitura");
    }

    @Test
    void companionCarriesTheReasonOfItsMood() throws Exception {
        // Seven nights of 6 h: Energia 16, so the companion is tired and says why.
        PlayerRef ref = new PlayerRef(ISSUER, "player-reason");
        for (int back = 1; back <= 7; back++) {
            recordNight(ref, back, LocalTime.of(23, 0), LocalTime.of(5, 0));
        }

        JsonNode tired = home("player-reason").path("companion");
        JsonNode nobody = home("player-reason-nobody").path("companion");

        assertThat(tired.path("mood").asString()).isEqualTo("cansado");
        assertThat(tired.path("reason").asString()).isEqualTo("Energia 16");
        assertThat(nobody.path("mood").asString()).isEqualTo("normal");
        assertThat(nobody.path("reason").isNull()).isTrue();
    }

    @Test
    void emptyPlayerHome() throws Exception {
        JsonNode home = home("player-nobody");

        assertThat(home.path("companion").path("mood").asString()).isEqualTo("normal");
        assertThat(home.path("energia").path("value").isNull()).isTrue();
        assertThat(home.path("energia").path("band").asString()).isEqualTo("sem_dados");
        assertThat(home.path("saude").isMissingNode()).isTrue();
        assertThat(home.path("maturity").valueStream().map(m -> m.path("habit").asString()))
                .containsExactly("sleep", "training", "reading");
        assertThat(home.path("maturity").get(0).path("stage").asString()).isEqualTo("Novo");
        assertThat(home.path("maturity").get(0).path("pointsToNext").asInt()).isEqualTo(10);
        assertThat(home.path("fadiga").isNull()).isTrue();
        assertThat(home.path("estresse").isNull()).isTrue();
        assertThat(home.path("conditions")).isEmpty();
        assertThat(home.path("stillQuestions")).isEmpty();
        assertThat(home.path("achievements")).isEmpty();
        assertThat(home.path("today").path("night").isNull()).isTrue();
        assertThat(home.path("today").path("checkin").isNull()).isTrue();
        assertThat(home.path("habits")
                        .valueStream()
                        .map(h -> h.path("habit").asString() + " "
                                + h.path("done").asInt() + "/"
                                + h.path("target").asInt()))
                .containsExactly("sleep 0/5", "training 0/3", "reading 0/5");
        assertThat(count("players")).isZero();
        assertThat(count("sleep_facts")).isZero();
        assertThat(count("night_facts")).isZero();
    }
}
