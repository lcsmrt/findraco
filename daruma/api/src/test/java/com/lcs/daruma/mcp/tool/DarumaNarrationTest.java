package com.lcs.daruma.mcp.tool;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.sleep.response.SleepPointsResponse;
import com.lcs.daruma.sleep.response.SleepRecordedResponse;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.response.EvolutionLineResponse;
import com.lcs.daruma.training.response.EvolutionViewResponse;
import com.lcs.daruma.training.response.RepRecordResponse;
import com.lcs.daruma.training.response.StrengthHeadlineResponse;
import com.lcs.daruma.training.response.TrainingResponse;
import com.lcs.daruma.training.response.TrainingSessionResponse;
import com.lcs.daruma.training.response.WorkoutRecordedResponse;
import com.lcs.daruma.training.response.WorkoutSetResponse;
import java.time.LocalDate;
import java.util.List;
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

    @Test
    void setsMarkTheLoadAddedToTheBody() {
        List<WorkoutSetResponse> sets =
                List.of(new WorkoutSetResponse("Barra fixa", "Barra fixa", false, true, 0, 5, 5, 3, 8, false));

        assertThat(DarumaNarration.sets(sets)).isEqualTo("Barra fixa +5 kg 3x8");
    }

    @Test
    void setsMarkWarmUps() {
        List<WorkoutSetResponse> sets = List.of(
                new WorkoutSetResponse(
                        "Supino reto com barra", "Supino reto com barra", false, false, 0, 20, 20, 1, 15, true),
                new WorkoutSetResponse(
                        "Supino reto com barra", "Supino reto com barra", false, false, 0, 40, 40, 3, 8, false));

        assertThat(DarumaNarration.sets(sets))
                .isEqualTo("Supino reto com barra 20 kg 1x15 (aquecimento), Supino reto com barra 40 kg 3x8");
    }

    @Test
    void setsSayPorLadoWhenUnilateral() {
        List<WorkoutSetResponse> sets = List.of(
                new WorkoutSetResponse("Panturrilha em pé", "Panturrilha em pé", true, false, 0, 40, 40, 1, 8, false),
                new WorkoutSetResponse("Panturrilha em pé", "Panturrilha em pé", false, false, 0, 60, 60, 2, 12, false),
                new WorkoutSetResponse("Cadeira flexora", "Mesa flexora", false, false, 0, 42.5, 42.5, 3, 10, false));
        WorkoutRecordedResponse workout =
                new WorkoutRecordedResponse("k", LocalDate.of(2026, 12, 1), "Bernal", null, 50, 7, 350, sets);
        TrainingResponse training = new TrainingResponse(
                4,
                List.of(),
                List.of(),
                List.of(new TrainingSessionResponse(
                        "k", LocalDate.of(2026, 12, 1), "Bernal", null, 50, 7, 350, 100, sets)),
                List.of(),
                List.of(),
                List.of());
        String expected =
                "Panturrilha em pé 40 kg por lado 1x8, Panturrilha em pé 60 kg 2x12, Cadeira flexora em Mesa flexora 42,5 kg 3x10";

        assertThat(DarumaNarration.workout(workout)).contains(expected);
        assertThat(DarumaNarration.training(training)).contains(expected);
    }

    private static EvolutionViewResponse view(StrengthHeadlineResponse headline, boolean stale) {
        return new EvolutionViewResponse(List.of(), headline, stale, null, 0);
    }

    private static EvolutionLineResponse line(
            Exercise exercise,
            boolean bodyweight,
            StrengthHeadlineResponse headline,
            boolean stale,
            List<RepRecordResponse> records) {
        return new EvolutionLineResponse(
                exercise,
                exercise.displayName(),
                null,
                null,
                false,
                bodyweight,
                exercise.rulerLift(),
                false,
                view(headline, stale),
                view(headline, stale),
                records);
    }

    @Test
    void trainingNarratesStrengthWithMarginAndSource() {
        LocalDate day = LocalDate.of(2026, 12, 3);
        List<EvolutionLineResponse> lines = List.of(
                line(
                        Exercise.SUPINO_RETO_BARRA,
                        false,
                        new StrengthHeadlineResponse(day, 40.0, 7, 30, 10, null),
                        false,
                        List.of()),
                line(
                        Exercise.BARRA_FIXA,
                        true,
                        new StrengthHeadlineResponse(day, 84.8667, 7, 5, 8, 62.0),
                        false,
                        List.of()),
                line(
                        Exercise.AGACHAMENTO_LIVRE,
                        false,
                        new StrengthHeadlineResponse(LocalDate.of(2026, 8, 1), 70.0, 6, 60, 5, null),
                        true,
                        List.of()));

        assertThat(DarumaNarration.evolution(lines))
                .isEqualTo(
                        " Força estimada (até 10 reps): Supino reto com barra: força estimada 40 kg ±7%, de 30 kg × 10 "
                                + "em 03/12; Barra fixa: força estimada 84,9 kg ±7%, de corpo + 5 kg × 8 em 03/12.");
    }

    @Test
    void trainingNarratesRecordTables() {
        LocalDate day = LocalDate.of(2026, 12, 3);
        List<EvolutionLineResponse> lines = List.of(
                line(
                        Exercise.SUPINO_RETO_BARRA,
                        false,
                        null,
                        false,
                        List.of(new RepRecordResponse(8, 40, day), new RepRecordResponse(10, 35, day))),
                line(
                        Exercise.BARRA_FIXA,
                        true,
                        null,
                        false,
                        List.of(new RepRecordResponse(8, 5, day), new RepRecordResponse(10, 0, day))));

        assertThat(DarumaNarration.evolution(lines))
                .isEqualTo(" Recordes: Supino reto com barra 8×40 kg, 10×35 kg; Barra fixa 8×+5 kg, 10×peso do corpo.");
    }
}
