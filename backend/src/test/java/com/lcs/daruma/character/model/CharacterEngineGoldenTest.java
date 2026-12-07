package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.training.model.Exercise;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Fixed facts with their expected derived state, one entry per rules version. A change of any rule value without a bump
 * of {@code Rules.CURRENT.version()} changes the summary and fails this test; a bump has no entry and fails it too, so
 * the new expectation is written deliberately.
 */
class CharacterEngineGoldenTest {

    private static final Map<Integer, String> GOLDEN = Map.of(3, """
                    rules=3
                    energia=84.00 ALTA
                    fadiga=46.12 shown=true
                    estresse=75.00
                    saude=92.00
                    conditions=DOR_MUSCULAR/PEITO,DOR_MUSCULAR/COSTAS
                    vigor=55.95 Bom
                    forca=2.80 AGACHAMENTO_LIVRE:116.67:Novato,SUPINO_RETO_BARRA:81.67:Novato
                    resistencia=44.20 Bom
                    sabedoria=95/0
                    weeks=SLEEP:3/5 bal=2 streak=0,TRAINING:1/3 bal=0 streak=0,READING:3/5 bal=0 streak=0
                    rendimento=a:100.00,b:100.00,c:100.00
                    mood=ESTRESSADO
                    suggestions=[Evite treinar peito até 10/12., Evite treinar costas até 10/12., Faltam 2 treinos para a meta; dias livres: quinta-feira, sexta-feira, sábado, domingo., Faltam 2 dias de leitura para a meta., Seu despertar variou 66 min em média; regularidade é o que mais pesa no sono.]
                    """);

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static CharacterInput facts() {
        LocalDate today = d("2026-12-10");
        List<SleepNight> nights = new ArrayList<>();
        for (int back = 1; back <= 28; back++) {
            LocalDate day = today.minusDays(back);
            int minutes = back % 5 == 0 ? 330 : 450 + (back % 3) * 15;
            String midpoint = back % 7 == 0 ? "05:30" : "03:" + (back % 2 == 0 ? "00" : "20");
            nights.add(NightFixtures.nightAround(day.toString(), midpoint, minutes));
        }
        List<WorkoutInput> sessions = List.of(
                new WorkoutInput(
                        "a",
                        d("2026-11-23"),
                        "Bulk",
                        60,
                        8,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 40, 4, 5),
                                new SetInput(Exercise.LEG_PRESS, 0, 180, 3, 10))),
                new WorkoutInput(
                        "b",
                        d("2026-11-30"),
                        "Bulk",
                        70,
                        7,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 20, 50, 4, 5),
                                new SetInput(Exercise.AGACHAMENTO_LIVRE, 20, 80, 3, 5))),
                new WorkoutInput(
                        "c",
                        d("2026-12-08"),
                        "Bernal",
                        65,
                        9,
                        List.of(
                                new SetInput(Exercise.SUPINO_RETO_BARRA, 10, 60, 5, 3),
                                new SetInput(Exercise.PUXADA_FRONTAL, 0, 55, 4, 10))));
        Map<DayOfWeek, LocalTime> wake = Map.of(
                DayOfWeek.MONDAY, LocalTime.of(6, 0),
                DayOfWeek.TUESDAY, LocalTime.of(6, 0),
                DayOfWeek.WEDNESDAY, LocalTime.of(6, 0),
                DayOfWeek.THURSDAY, LocalTime.of(6, 0),
                DayOfWeek.FRIDAY, LocalTime.of(6, 0),
                DayOfWeek.SATURDAY, LocalTime.of(8, 0),
                DayOfWeek.SUNDAY, LocalTime.of(8, 0));
        return new CharacterInput(
                today,
                new ProfileInput(d("1980-05-10"), Sex.M),
                List.of(new SettingsInput(d("2026-11-01"), Instant.parse("2026-11-01T12:00:00Z"), 3, 5, wake)),
                nights,
                List.of(new LegacyNightInput(d("2026-10-20"), "fiz")),
                List.of(new CheckinInput(d("2026-12-10"), 4, 5, 5, 4), new CheckinInput(d("2026-12-09"), 3, 6, 4, 5)),
                List.of(new AnswerInput(
                        d("2026-12-06"),
                        ConditionCode.DOR_MUSCULAR,
                        com.lcs.daruma.training.model.MuscleGroup.PEITO,
                        true)),
                sessions,
                List.of(
                        new ReadingInput("r1", d("2026-12-07"), 1, 30),
                        new ReadingInput("r2", d("2026-12-08"), 1, 45),
                        new ReadingInput("r3", d("2026-12-09"), 2, 20)),
                List.of(
                        new BookInput(1, "Meditações", KnowledgeArea.FILOSOFIA, 300),
                        new BookInput(2, "Sapiens", KnowledgeArea.HISTORIA, 500)),
                List.of(new WeightInput(d("2026-11-01"), 82.5)),
                List.of(new Vo2Input(d("2026-11-10"), 44.2, "watch")),
                List.of(),
                Map.of());
    }

    static String summary(CharacterState state) {
        return String.join(
                "\n",
                "rules=" + state.rulesVersion(),
                "energia=" + number(state.status().energia().value().orElse(-1)) + " "
                        + state.status().energia().band(),
                "fadiga=" + number(state.status().fadiga()) + " shown="
                        + state.status().fadigaShown(),
                "estresse=" + number(state.status().estresse().orElse(-1)),
                "saude=" + number(state.weeks().saude()),
                "conditions="
                        + state.conditions().stream()
                                .map(c -> c.code() + "/" + c.muscleGroup())
                                .collect(Collectors.joining(",")),
                "vigor=" + number(state.vigor().value().orElse(-1)) + " "
                        + state.vigor().tier().map(Tier::name).orElse("-"),
                "forca=" + number(state.forca().overall().orElse(-1)) + " "
                        + state.forca().lifts().stream()
                                .map(l -> l.exercise() + ":" + number(l.e1rm()) + ":"
                                        + l.tier().map(Tier::name).orElse("-"))
                                .collect(Collectors.joining(",")),
                "resistencia=" + number(state.resistencia().vo2max().orElse(-1)) + " "
                        + state.resistencia().tier().map(Tier::name).orElse("-"),
                "sabedoria=" + state.sabedoria().totalPages() + "/"
                        + state.sabedoria().booksFinished(),
                "weeks="
                        + java.util.Arrays.stream(Habit.values())
                                .map(h -> h + ":"
                                        + state.weeks()
                                                .week(h, d("2026-12-10").with(DayOfWeek.MONDAY))
                                                .count()
                                        + "/"
                                        + state.weeks()
                                                .week(h, d("2026-12-10").with(DayOfWeek.MONDAY))
                                                .target()
                                        + " bal=" + state.weeks().balance(h) + " streak="
                                        + state.weeks().streak(h))
                                .collect(Collectors.joining(",")),
                "rendimento="
                        + state.rendimentoBySession().entrySet().stream()
                                .sorted(Map.Entry.comparingByKey())
                                .map(e -> e.getKey() + ":" + number(e.getValue() * 100))
                                .collect(Collectors.joining(",")),
                "mood=" + state.mood(),
                "suggestions=" + state.suggestions());
    }

    private static String number(double value) {
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Test
    void rulesVersionThreeGoldenSet() {
        String expected = GOLDEN.get(Rules.CURRENT.version());

        assertThat(expected)
                .as("a golden entry for rules version %d", Rules.CURRENT.version())
                .isNotNull();
        assertThat(summary(CharacterEngine.compute(facts(), Rules.CURRENT))).isEqualTo(expected.stripTrailing());
    }
}
