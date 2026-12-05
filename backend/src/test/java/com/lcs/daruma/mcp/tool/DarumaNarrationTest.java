package com.lcs.daruma.mcp.tool;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.score.response.AreaResponse;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.score.response.FocusResponse;
import com.lcs.daruma.score.response.OpenNightResponse;
import com.lcs.daruma.score.response.WeekNightResponse;
import com.lcs.daruma.score.response.WeekResponse;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The narration is a fixed template over values: the same values always read the same way. */
class DarumaNarrationTest {

    private static final ZoneOffset SAO_PAULO = ZoneOffset.ofHours(-3);

    /** Monday 14/12/2026 at 23:59, when the week of 7 to 13 December closes. */
    private static final OffsetDateTime CLOSES_14_12 = OffsetDateTime.of(2026, 12, 14, 23, 59, 0, 0, SAO_PAULO);

    private static OpenNightResponse open(int day, OffsetDateTime deadline) {
        return new OpenNightResponse(LocalDate.of(2026, 12, day), deadline);
    }

    private static CharacterResponse character(List<OpenNightResponse> openNights) {
        return new CharacterResponse(
                1,
                2,
                80,
                30,
                100,
                85,
                new FocusResponse("sono", "corpo"),
                List.of(new AreaResponse("corpo", "Corpo", true)),
                new WeekResponse(LocalDate.of(2026, 12, 7), List.<WeekNightResponse>of(), 3, 5),
                openNights,
                LocalDate.of(2026, 12, 4),
                null);
    }

    @Test
    void severalOpenNightsOfOneWeekShareTheirDeadline() {
        String text = DarumaNarration.openNights(List.of(open(11, CLOSES_14_12), open(12, CLOSES_14_12)));

        assertThat(text).isEqualTo("2 noites sem registro (sex 11, sáb 12) · prazo seg 14/12 23h59");
    }

    @Test
    void oneOpenNightIsSingular() {
        assertThat(DarumaNarration.openNights(List.of(open(13, CLOSES_14_12))))
                .isEqualTo("1 noite sem registro (dom 13) · prazo seg 14/12 23h59");
    }

    @Test
    void nightsOfTwoOpenWeeksReadAsTwoGroupsEachWithItsOwnDeadline() {
        OffsetDateTime nextClose = OffsetDateTime.of(2026, 12, 21, 23, 59, 0, 0, SAO_PAULO);

        String text = DarumaNarration.openNights(List.of(open(13, CLOSES_14_12), open(14, nextClose)));

        assertThat(text)
                .isEqualTo("1 noite sem registro (dom 13) · prazo seg 14/12 23h59; "
                        + "1 noite sem registro (seg 14) · prazo seg 21/12 23h59");
    }

    @Test
    void noOpenNightSaysNothing() {
        assertThat(DarumaNarration.openNights(List.of())).isEmpty();
    }

    @Test
    void theCharacterReadsAsOneLineThenTheOpenNights() {
        assertThat(DarumaNarration.character(character(List.of(open(13, CLOSES_14_12)))))
                .isEqualTo("Nível 2 · 80 XP (30/100 para o próximo nível) · HP 85 · 3/5 nesta semana. "
                        + "1 noite sem registro (dom 13) · prazo seg 14/12 23h59.");
        assertThat(DarumaNarration.character(character(List.of())))
                .isEqualTo("Nível 2 · 80 XP (30/100 para o próximo nível) · HP 85 · 3/5 nesta semana.");
    }

    @Test
    void aRecordedNightNamesTheNightTheResultAndTheXp() {
        CharacterResponse character = character(List.of());

        assertThat(DarumaNarration.recorded(LocalDate.of(2026, 12, 2), NightResult.FIZ, 10, character))
                .startsWith("Noite de 02/12 registrada: fiz. +10 XP. Nível 2");
        assertThat(DarumaNarration.recorded(LocalDate.of(2026, 12, 2), NightResult.FALHEI, -10, character))
                .startsWith("Noite de 02/12 registrada: falhei. -10 XP. ");
        assertThat(DarumaNarration.recorded(LocalDate.of(2026, 12, 2), NightResult.FOLGA, 0, character))
                .startsWith("Noite de 02/12 registrada: folga. sem XP novo. ");
    }

    @Test
    void aRemovedFolgaNamesTheNight() {
        assertThat(DarumaNarration.folgaRemoved(LocalDate.of(2026, 12, 5), character(List.of())))
                .startsWith("Folga de 05/12 desmarcada. Nível 2");
    }
}
