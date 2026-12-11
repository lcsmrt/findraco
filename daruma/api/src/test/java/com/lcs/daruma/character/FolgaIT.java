package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.lcs.daruma.character.exception.CharacterExceptions;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.response.FolgaUsedResponse;
import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.character.service.FolgaService;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.shared.error.DarumaProblemType;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Spending a folga: it counts a day for its own habit only, and the rules refuse what they refuse. */
class FolgaIT extends AbstractDarumaIT {

    /** Wednesday 9 December 2026; the week of 7 December is the current one and 30 November the previous. */
    private static final Instant NOW =
            ZonedDateTime.of(2026, 12, 9, 12, 0, 0, 0, PlayerZones.DEFAULT).toInstant();

    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 8);

    @Autowired
    private FolgaService folgas;

    @Autowired
    private SleepService sleep;

    @Autowired
    private CharacterService characters;

    private static PlayerRef ref(String subject) {
        return new PlayerRef(ISSUER, subject);
    }

    private void goodNight(String subject, LocalDate night) {
        sleep.record(
                ref(subject),
                new RecordSleepCommand(night, LocalTime.of(23, 0), LocalTime.of(6, 30), 3, null, null, NightSource.MCP),
                NOW);
    }

    /** A player whose week of 23 November closed good for Sono, earning one Sono folga. */
    private PlayerRef withSonoFolga(String subject) {
        for (int offset = 0; offset < 5; offset++) {
            goodNight(subject, LocalDate.of(2026, 11, 23).plusDays(offset));
        }
        return ref(subject);
    }

    @Test
    void folgaSpentCountsForItsHabitOnly() {
        PlayerRef player = withSonoFolga("player-folga-spent");
        CharacterView before = characters.view(player, null, NOW);
        assertThat(before.state().weeks().balance(Habit.SLEEP)).isEqualTo(1);

        FolgaUsedResponse used = folgas.use(player, Habit.SLEEP, TUESDAY, NOW);

        assertThat(used.habit()).isEqualTo("sleep");
        assertThat(used.day()).isEqualTo(TUESDAY);
        assertThat(used.folgasLeft()).isZero();
        assertThat(count("folga_uses")).isEqualTo(1);
        WeekResponse week = characters.week(player, null, null, NOW);
        assertThat(week.habits().stream().map(h -> h.habit() + " " + h.done() + " " + h.folgaUsed()))
                .containsExactly("sleep 1 1", "training 0 0", "reading 0 0");
        assertThat(week.habits().stream().map(h -> h.folgas())).containsExactly(0, 0, 0);
        assertThat(week.days().get(1).folgas()).containsExactly("sleep");
        // A folga never moves Energia, Fadiga, maturity or what the day shows as slept.
        HomeResponse beforeHome = HomeResponse.of(before, Map.of());
        HomeResponse afterHome = HomeResponse.of(characters.view(player, null, NOW), Map.of());
        assertThat(afterHome.energia()).isEqualTo(beforeHome.energia());
        assertThat(afterHome.fadiga()).isEqualTo(beforeHome.fadiga());
        assertThat(afterHome.maturity()).isEqualTo(beforeHome.maturity());
        assertThat(week.days().get(1).night()).isNull();
    }

    @Test
    void folgaRefusals() {
        PlayerRef nothing = ref("player-folga-none");
        PlayerRef holder = withSonoFolga("player-folga-refused");
        goodNight("player-folga-refused", TUESDAY);

        assertRefused(
                () -> folgas.use(nothing, Habit.TRAINING, TUESDAY, NOW),
                DarumaProblemType.NO_FOLGA_AVAILABLE,
                "Sem folga de treino disponível.");
        assertRefused(
                () -> folgas.use(holder, Habit.SLEEP, LocalDate.of(2026, 11, 20), NOW),
                DarumaProblemType.FOLGA_OUTSIDE_WINDOW,
                "Folga só vale para esta semana (ou a anterior, até segunda).");
        assertRefused(
                () -> folgas.use(holder, Habit.SLEEP, TUESDAY, NOW),
                DarumaProblemType.DAY_ALREADY_COUNTS,
                "Esse dia já conta para a meta.");

        assertThat(count("folga_uses")).isZero();
    }

    private static void assertRefused(Runnable use, DarumaProblemType type, String message) {
        assertThatThrownBy(use::run)
                .isInstanceOfSatisfying(CharacterExceptions.FolgaRefusedException.class, exception -> {
                    assertThat(exception.type()).isEqualTo(type);
                    assertThat(exception.getMessage()).isEqualTo(message);
                });
    }
}
