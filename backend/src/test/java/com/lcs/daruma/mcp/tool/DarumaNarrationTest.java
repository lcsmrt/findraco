package com.lcs.daruma.mcp.tool;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.sleep.response.SleepPointsResponse;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** The narration is a fixed template over values: the same values always read the same way. */
class DarumaNarrationTest {

    @Test
    void aRecordedNightReadsItsLengthPointsGoodnessRegularityAndWakeDrift() {
        SleepRecordedResponse night = new SleepRecordedResponse(
                LocalDate.of(2026, 12, 6),
                450,
                new SleepPointsResponse(true, true, false, 2),
                null,
                SleepRecordedResponse.NO_REGULARITY_DATA,
                true,
                40,
                null,
                null,
                0,
                null);

        assertThat(DarumaNarration.sleep(night))
                .isEqualTo("Noite de 06/12 registrada: 7h30 de sono, 2 de 3 pontos (duração, horário), noite boa; "
                        + "sem dados de regularidade. Despertar 40 min depois da meta.");
    }

    @Test
    void aWeakNightWithAnIndexAndNoTargetSaysNeitherDriftNorGood() {
        SleepRecordedResponse night = new SleepRecordedResponse(
                LocalDate.of(2026, 12, 6),
                300,
                new SleepPointsResponse(false, false, false, 0),
                61.5,
                null,
                false,
                null,
                null,
                null,
                150,
                null);

        assertThat(DarumaNarration.sleep(night))
                .isEqualTo("Noite de 06/12 registrada: 5h00 de sono, 0 de 3 pontos, noite fraca; "
                        + "regularidade (SRI) 61,5.");
    }

    @Test
    void sleepNarrationAddsTheEnergiaChange() {
        SleepRecordedResponse night = new SleepRecordedResponse(
                LocalDate.of(2026, 12, 6),
                435,
                new SleepPointsResponse(true, true, false, 2),
                null,
                SleepRecordedResponse.NO_REGULARITY_DATA,
                true,
                null,
                83,
                81,
                15,
                null);

        assertThat(DarumaNarration.sleep(night))
                .isEqualTo("Noite de 06/12 registrada: 7h15 de sono, 2 de 3 pontos (duração, horário), noite boa; "
                        + "sem dados de regularidade. Energia 83 → 81.");
    }
}
