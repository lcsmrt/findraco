package com.lcs.daruma.character.model;

import static com.lcs.daruma.character.model.NightFixtures.night;
import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.MuscleGroup;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ConditionEngineTest {

    private static final Rules RULES = Rules.CURRENT;

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static SleepNight good(String date) {
        return night(date, "23:00", "07:00");
    }

    private static SleepNight shortNight(String date) {
        return NightFixtures.nightAround(date, "06:00", 300);
    }

    private static SetInput sets(Exercise exercise, int sets) {
        return new SetInput(exercise, 20, 10, sets, 8);
    }

    private static WorkoutInput workout(String day, int effort, SetInput... sets) {
        return new WorkoutInput("w-" + day, d(day), "Bulk", 60, effort, List.of(sets), d(day).atTime(12, 0));
    }

    private static WorkoutInput chest(String day, int effort, int sets) {
        return workout(day, effort, sets(Exercise.SUPINO_RETO_BARRA, sets - 2), sets(Exercise.CRUCIFIXO_MAQUINA, 2));
    }

    private static ConditionEngine engine(
            String today,
            List<SleepNight> nights,
            List<WorkoutInput> sessions,
            List<CheckinInput> checkins,
            List<AnswerInput> answers) {
        LocalDate day = d(today);
        Map<LocalDate, NightScore> scored = NightScoring.scoreAll(nights, RULES);
        FadigaSeries series = StatusEngine.fadigaSeries(day, scored, StatusEngine.byDay(checkins), sessions, RULES);
        return ConditionEngine.of(day, scored, series, sessions, checkins, answers, RULES);
    }

    private static ConditionEngine withSessions(String today, WorkoutInput... sessions) {
        return engine(today, List.of(), List.of(sessions), List.of(), List.of());
    }

    private static boolean hasDor(ConditionEngine engine, String day, MuscleGroup group) {
        return engine.activeOn(d(day)).stream()
                .anyMatch(c -> c.code() == ConditionCode.DOR_MUSCULAR && c.muscleGroup() == group);
    }

    private static FadigaSeries series(String start, double... values) {
        Map<LocalDate, Double> after = new TreeMap<>();
        for (int i = 0; i < values.length; i++) {
            after.put(d(start).plusDays(i), values[i]);
        }
        return new FadigaSeries(after, after);
    }

    private static boolean overloaded(FadigaSeries series, String day) {
        ConditionEngine engine = ConditionEngine.of(d(day), Map.of(), series, List.of(), List.of(), List.of(), RULES);
        return engine.sobrecarregadoOn(d(day));
    }

    @Test
    void effortSevenWithFourChestSetsSetsDorMuscularThroughDayPlusTwo() {
        ConditionEngine engine = withSessions("2026-12-10", chest("2026-12-08", 7, 4));

        assertThat(hasDor(engine, "2026-12-07", MuscleGroup.PEITO)).isFalse();
        assertThat(hasDor(engine, "2026-12-08", MuscleGroup.PEITO)).isTrue();
        assertThat(hasDor(engine, "2026-12-10", MuscleGroup.PEITO)).isTrue();
        assertThat(hasDor(engine, "2026-12-11", MuscleGroup.PEITO)).isFalse();
        assertThat(engine.active())
                .singleElement()
                .satisfies(c -> assertThat(c.endsOn()).isEqualTo(d("2026-12-10")));
    }

    @Test
    void effortSixOrThreeSetsDoNotSetDorMuscular() {
        assertThat(withSessions("2026-12-09", chest("2026-12-08", 6, 4)).active())
                .isEmpty();
        assertThat(withSessions("2026-12-09", chest("2026-12-08", 9, 3)).active())
                .isEmpty();
    }

    @Test
    void sorenessFiveOnTheLastDayExtendsDorByOneDayAndFourDoesNot() {
        WorkoutInput session = chest("2026-12-08", 8, 4);
        ConditionEngine five = engine(
                "2026-12-11",
                List.of(),
                List.of(session),
                List.of(new CheckinInput(d("2026-12-10"), 4, 4, 4, 5)),
                List.of());
        ConditionEngine four = engine(
                "2026-12-11",
                List.of(),
                List.of(session),
                List.of(new CheckinInput(d("2026-12-10"), 4, 4, 4, 4)),
                List.of());

        assertThat(hasDor(five, "2026-12-11", MuscleGroup.PEITO)).isTrue();
        assertThat(hasDor(five, "2026-12-12", MuscleGroup.PEITO)).isFalse();
        assertThat(hasDor(four, "2026-12-11", MuscleGroup.PEITO)).isFalse();
    }

    @Test
    void aNoAnswerEndsDorThatDayAndOtherGroupsStay() {
        WorkoutInput session =
                workout("2026-12-08", 8, sets(Exercise.SUPINO_RETO_BARRA, 4), sets(Exercise.PUXADA_FRONTAL, 4));
        ConditionEngine engine = engine(
                "2026-12-09",
                List.of(),
                List.of(session),
                List.of(),
                List.of(new AnswerInput(d("2026-12-09"), ConditionCode.DOR_MUSCULAR, MuscleGroup.PEITO, false)));

        assertThat(hasDor(engine, "2026-12-08", MuscleGroup.PEITO)).isTrue();
        assertThat(hasDor(engine, "2026-12-09", MuscleGroup.PEITO)).isFalse();
        assertThat(hasDor(engine, "2026-12-09", MuscleGroup.COSTAS)).isTrue();
        assertThat(hasDor(engine, "2026-12-10", MuscleGroup.COSTAS)).isTrue();
    }

    @Test
    void anActiveDorAsksStillOnceUntilAnsweredThatDay() {
        WorkoutInput session = chest("2026-12-08", 8, 4);

        ConditionEngine unanswered = withSessions("2026-12-09", session);
        assertThat(unanswered.stillQuestions(d("2026-12-09"))).singleElement().satisfies(q -> {
            assertThat(q.muscleGroup()).isEqualTo(MuscleGroup.PEITO);
            assertThat(q.text()).isEqualTo("Ainda com dor em peito?");
        });
        assertThat(unanswered.stillQuestions(d("2026-12-08"))).isEmpty();

        ConditionEngine answeredYes = engine(
                "2026-12-09",
                List.of(),
                List.of(session),
                List.of(),
                List.of(new AnswerInput(d("2026-12-09"), ConditionCode.DOR_MUSCULAR, MuscleGroup.PEITO, true)));
        assertThat(answeredYes.stillQuestions(d("2026-12-09"))).isEmpty();
    }

    @Test
    void privadoDeSonoAsksNothing() {
        ConditionEngine engine = engine(
                "2026-12-03",
                List.of(shortNight("2026-12-01"), shortNight("2026-12-02")),
                List.of(),
                List.of(),
                List.of());

        assertThat(engine.active()).extracting(Condition::code).containsExactly(ConditionCode.PRIVADO_DE_SONO);
        assertThat(engine.stillQuestions(d("2026-12-03"))).isEmpty();
    }

    @Test
    void twoConsecutiveShortNightsSetPrivadoAndTwoGoodOnesEndIt() {
        List<SleepNight> nights = new ArrayList<>(List.of(shortNight("2026-12-01"), shortNight("2026-12-02")));

        ConditionEngine set = engine("2026-12-03", nights, List.of(), List.of(), List.of());
        assertThat(set.active()).singleElement().satisfies(c -> {
            assertThat(c.code()).isEqualTo(ConditionCode.PRIVADO_DE_SONO);
            assertThat(c.exit()).isEqualTo("Sai com 2 boas noites seguidas.");
        });

        nights.add(good("2026-12-03"));
        assertThat(engine("2026-12-04", nights, List.of(), List.of(), List.of()).privadoOn(d("2026-12-04")))
                .isTrue();
        nights.add(good("2026-12-04"));
        assertThat(engine("2026-12-05", nights, List.of(), List.of(), List.of()).privadoOn(d("2026-12-05")))
                .isFalse();
    }

    @Test
    void constantFiveHourNightsNeverEndPrivadoDeSono() {
        // Regular and well timed, but 5 h: two points without the duration floor, so no night is good.
        List<SleepNight> nights = new ArrayList<>();
        for (int day = 1; day <= 7; day++) {
            nights.add(NightFixtures.nightAround("2026-12-0" + day, "03:00", 300));
        }

        for (int day = 3; day <= 8; day++) {
            assertThat(engine("2026-12-0" + day, nights, List.of(), List.of(), List.of())
                            .privadoOn(d("2026-12-0" + day)))
                    .as("Privado de sono on 2026-12-0%d", day)
                    .isTrue();
        }
    }

    @Test
    void oneShortNightOrTwoWithAGapDoNotSetPrivado() {
        assertThat(engine("2026-12-04", List.of(shortNight("2026-12-02")), List.of(), List.of(), List.of())
                        .privadoOn(d("2026-12-04")))
                .isFalse();
        assertThat(engine(
                                "2026-12-05",
                                List.of(shortNight("2026-12-02"), shortNight("2026-12-04")),
                                List.of(),
                                List.of(),
                                List.of())
                        .privadoOn(d("2026-12-05")))
                .isFalse();
    }

    @Test
    void fadigaAtSeventyOnTenOfFourteenDaysSetsSobrecarregadoAndNineDoNot() {
        FadigaSeries ten = series("2026-12-01", 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 60, 60, 60, 60);
        assertThat(overloaded(ten, "2026-12-09")).isFalse();
        assertThat(overloaded(ten, "2026-12-10")).isTrue();
        assertThat(overloaded(ten, "2026-12-14")).isTrue();

        FadigaSeries nine = series("2026-12-01", 80, 80, 80, 80, 80, 80, 80, 80, 80, 60, 60, 60, 60, 60);
        assertThat(overloaded(nine, "2026-12-14")).isFalse();
    }

    @Test
    void threeDaysUnderFiftyEndSobrecarregado() {
        FadigaSeries series = series("2026-12-01", 80, 80, 80, 80, 80, 80, 80, 80, 80, 80, 60, 40, 40, 49, 40, 40);

        assertThat(overloaded(series, "2026-12-13")).isTrue(); // only 2 days under 50
        assertThat(overloaded(series, "2026-12-14")).isFalse(); // 40, 40, 49: three in a row
    }

    @Test
    void sixGoodNightsOfSevenSetDescansadoThatLastsTwoDaysAfterItStopsHolding() {
        List<SleepNight> nights = List.of(
                good("2026-12-01"),
                good("2026-12-02"),
                good("2026-12-03"),
                good("2026-12-04"),
                good("2026-12-05"),
                good("2026-12-06"),
                shortNight("2026-12-07"));
        ConditionEngine engine = engine("2026-12-08", nights, List.of(), List.of(), List.of());

        assertThat(engine.descansadoOn(d("2026-12-08"))).isTrue();
        assertThat(engine.descansadoOn(d("2026-12-09"))).isTrue();
        assertThat(engine.descansadoOn(d("2026-12-10"))).isTrue();
        assertThat(engine.descansadoOn(d("2026-12-11"))).isFalse();
        assertThat(engine("2026-12-08", nights.subList(1, 7), List.of(), List.of(), List.of())
                        .descansadoOn(d("2026-12-08")))
                .isFalse(); // five good nights in the window
    }

    /** The origin, effect and exit sentence of the one active condition with this code. */
    private static List<String> texts(List<Condition> conditions, ConditionCode code) {
        Condition condition =
                conditions.stream().filter(c -> c.code() == code).findFirst().orElseThrow();
        return List.of(condition.origin(), condition.effect(), condition.exit());
    }

    @Test
    void dorExitNamesTheEndRelativeToToday() {
        // The chest session of 12-02 (effort 8, 4 sets) ends the soreness on 12-04.
        WorkoutInput session = chest("2026-12-02", 8, 4);
        String tail = ", ou quando você disser no check-in que a dor passou.";

        assertThat(exitOf(withSessions("2026-12-03", session))).isEqualTo("Passa amanhã" + tail);
        assertThat(exitOf(withSessions("2026-12-04", session))).isEqualTo("Passa hoje" + tail);
        assertThat(exitOf(withSessions("2026-12-02", session))).isEqualTo("Passa em 04/12" + tail);
    }

    private static String exitOf(ConditionEngine engine) {
        return engine.active().stream()
                .filter(c -> c.code() == ConditionCode.DOR_MUSCULAR)
                .findFirst()
                .orElseThrow()
                .exit();
    }

    @Test
    void everyConditionCarriesOriginEffectEndAndAnExitSentence() {
        List<Condition> all = new ArrayList<>();
        all.addAll(engine(
                        "2026-12-03",
                        List.of(shortNight("2026-12-01"), shortNight("2026-12-02")),
                        List.of(chest("2026-12-02", 8, 4)),
                        List.of(),
                        List.of())
                .active());
        all.addAll(engine(
                        "2026-12-08",
                        List.of(
                                good("2026-12-01"),
                                good("2026-12-02"),
                                good("2026-12-03"),
                                good("2026-12-04"),
                                good("2026-12-05"),
                                good("2026-12-06"),
                                good("2026-12-07")),
                        List.of(),
                        List.of(),
                        List.of())
                .active());
        FadigaSeries series = series("2026-12-01", 80, 80, 80, 80, 80, 80, 80, 80, 80, 80);
        all.addAll(ConditionEngine.of(d("2026-12-10"), Map.of(), series, List.of(), List.of(), List.of(), RULES)
                .active());

        assertThat(all)
                .extracting(Condition::code)
                .containsExactlyInAnyOrder(
                        ConditionCode.DOR_MUSCULAR,
                        ConditionCode.PRIVADO_DE_SONO,
                        ConditionCode.DESCANSADO,
                        ConditionCode.SOBRECARREGADO);
        assertThat(all).allSatisfy(c -> {
            assertThat(c.name()).isEqualTo(c.code().label());
        });
        assertThat(texts(all, ConditionCode.DOR_MUSCULAR))
                .containsExactly(
                        "Treino de 02/12 com esforço 8 e 4 séries de peito.",
                        "Evite treinar peito pesado até amanhã.",
                        "Passa amanhã, ou quando você disser no check-in que a dor passou.");
        assertThat(texts(all, ConditionCode.PRIVADO_DE_SONO))
                .containsExactly(
                        "Duas noites seguidas com menos de 6 h de sono.",
                        "O treino rende 10% menos.",
                        "Sai com 2 boas noites seguidas.");
        assertThat(texts(all, ConditionCode.SOBRECARREGADO))
                .containsExactly(
                        "Fadiga em 70 ou mais em 10 dos últimos 14 dias.",
                        "A Fadiga alta faz o treino render menos.",
                        "Sai com 3 dias seguidos com Fadiga abaixo de 50.");
        assertThat(texts(all, ConditionCode.DESCANSADO))
                .containsExactly(
                        "6 das últimas 7 noites foram boas.",
                        "O treino rende 10% mais.",
                        "Dura enquanto 6 de 7 noites forem boas, e mais 2 dias.");
        assertThat(all.stream()
                        .filter(c -> c.code() == ConditionCode.DOR_MUSCULAR)
                        .findFirst()
                        .orElseThrow()
                        .endsOn())
                .isEqualTo(d("2026-12-04"));
        assertThat(all.stream().filter(c -> c.kind() == ConditionKind.BUFF))
                .extracting(Condition::code)
                .containsExactly(ConditionCode.DESCANSADO);
    }
}
