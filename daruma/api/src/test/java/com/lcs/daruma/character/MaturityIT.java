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
import com.lcs.daruma.support.AbstractDarumaIT;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** What the stored facts hand the maturity rules: the local time each key was first recorded. */
class MaturityIT extends AbstractDarumaIT {

    private static final String PLAYER = "player-maturity";

    @Autowired
    private ReadingService reading;

    @Test
    void aCorrectionKeepsTheTimeOfItsFirstRecording() {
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
    }

    private static RecordReadingCommand command(long book, int pages, LocalDate day, String key) {
        return new RecordReadingCommand(book, pages, day, key, null, NightSource.MCP);
    }
}
