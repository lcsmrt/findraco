package com.lcs.daruma.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.lcs.daruma.character.model.ReadingInput;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.reading.model.RecordReadingCommand;
import com.lcs.daruma.reading.model.SaveBookCommand;
import com.lcs.daruma.reading.service.ReadingService;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.model.RecordSleepCommand;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.support.AbstractDarumaIT;
import com.lcs.daruma.training.model.RecordWorkoutCommand;
import com.lcs.daruma.training.model.WorkoutSetEntry;
import com.lcs.daruma.training.service.WorkoutService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** What the stored facts hand the maturity rules: the local time each key was first recorded. */
class MaturityIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-maturity";

    @Autowired
    private ReadingService reading;

    @Autowired
    private SleepService sleep;

    @Autowired
    private WorkoutService workouts;

    @Test
    void aCorrectionKeepsTheTimeOfItsFirstRecording() throws Exception {
        PlayerRef ref = new PlayerRef(ISSUER, PLAYER);
        long book = reading.saveBook(
                        ref, new SaveBookCommand(null, "Meditações", "Marco Aurélio", 320, "Filosofia", null, 3))
                .id();
        LocalDate day = LocalDate.of(2026, 12, 1);
        var firstOnTime =
                ZonedDateTime.of(2026, 12, 1, 21, 0, 0, 0, PlayerZones.DEFAULT).toInstant();
        var correctedAWeekLater =
                ZonedDateTime.of(2026, 12, 8, 9, 0, 0, 0, PlayerZones.DEFAULT).toInstant();
        var firstLate =
                ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, PlayerZones.DEFAULT).toInstant();

        reading.record(ref, command(book, 10, day, "on-time"), firstOnTime);
        reading.record(ref, command(book, 12, day, "on-time"), correctedAWeekLater);
        reading.record(ref, command(book, 5, day, "late"), firstLate);
        reading.record(ref, command(book, 6, day, "late"), firstLate.plusSeconds(60));

        var readings = reading.readingsOf(player(PLAYER));

        assertThat(readings)
                .extracting(ReadingInput::key, ReadingInput::pages, ReadingInput::firstRecorded)
                .containsExactlyInAnyOrder(
                        tuple("on-time", 12, LocalDateTime.of(2026, 12, 1, 21, 0)),
                        tuple("late", 6, LocalDateTime.of(2026, 12, 8, 10, 0)));

        // A night and a session corrected a week later keep the time of their first recording too.
        sleep.record(
                ref,
                new RecordSleepCommand(
                        LocalDate.of(2026, 11, 30),
                        LocalTime.of(23, 0),
                        LocalTime.of(6, 30),
                        3,
                        null,
                        null,
                        NightSource.MCP),
                atHome(12, 1, 9));
        sleep.record(
                ref,
                new RecordSleepCommand(
                        LocalDate.of(2026, 11, 30),
                        LocalTime.of(23, 30),
                        LocalTime.of(7, 0),
                        4,
                        null,
                        null,
                        NightSource.MCP),
                correctedAWeekLater);
        assertThat(sleep.nightsOf(player(PLAYER)))
                .extracting(night -> night.night(), night -> night.wakeFeeling(), night -> night.firstRecorded())
                .containsExactly(tuple(LocalDate.of(2026, 11, 30), 4, LocalDateTime.of(2026, 12, 1, 9, 0)));

        mcpClient(PLAYER, READ_WRITE)
                .callJson(
                        "cadastrar_academia",
                        Map.of(
                                "nome",
                                "Bulk",
                                "equipamentos",
                                List.of(Map.of("exercicio", "Supino reto com barra", "peso_base_kg", 20))));
        WorkoutSetEntry bench = new WorkoutSetEntry("Supino reto com barra", null, null, 10, 3, 8, false, null);
        workouts.record(
                ref,
                new RecordWorkoutCommand(null, day, "Bulk", null, 60, 8, List.of(bench), null, null, NightSource.MCP),
                firstOnTime);
        String sessionKey =
                workouts.sessionsOf(player(PLAYER)).getFirst().workout().key();
        workouts.record(
                ref,
                new RecordWorkoutCommand(
                        sessionKey, day, "Bulk", null, 45, 7, List.of(bench), null, null, NightSource.MCP),
                correctedAWeekLater);
        assertThat(workouts.sessionsOf(player(PLAYER)))
                .extracting(
                        stored -> stored.workout().minutes(),
                        stored -> stored.workout().firstRecorded())
                .containsExactly(tuple(45, LocalDateTime.of(2026, 12, 1, 21, 0)));
    }

    private static java.time.Instant atHome(int month, int dayOfMonth, int hour) {
        return ZonedDateTime.of(2026, month, dayOfMonth, hour, 0, 0, 0, PlayerZones.DEFAULT)
                .toInstant();
    }

    private static RecordReadingCommand command(long book, int pages, LocalDate day, String key) {
        return new RecordReadingCommand(book, pages, day, key, null, NightSource.MCP);
    }
}
