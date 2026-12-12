package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.lcs.daruma.reading.model.KnowledgeArea;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DailyQuestionsTest {

    private static final Rules RULES = Rules.CURRENT;
    private static final LocalDate TODAY = LocalDate.parse("2026-12-10");
    private static final BookInput MEDITACOES = new BookInput(1, "Meditações", KnowledgeArea.FILOSOFIA, 300);
    private static final BookInput SAPIENS = new BookInput(2, "Sapiens", KnowledgeArea.HISTORIA, 500);

    private static LocalDate d(String day) {
        return LocalDate.parse(day);
    }

    /** Good nights on each listed day, so the player has records and the night itself is not the question. */
    private static List<SleepNight> nights(String... days) {
        List<SleepNight> nights = new ArrayList<>();
        for (String day : days) {
            nights.add(NightFixtures.nightAround(day, "03:00", 480));
        }
        return nights;
    }

    private static WorkoutInput session(String day) {
        return new WorkoutInput("w-" + day, d(day), "Bulk", 60, 6, List.of(), d(day).atTime(20, 0));
    }

    private static ReadingInput reading(String day, long book, int pages) {
        return new ReadingInput("r-" + day + book, d(day), book, pages, d(day).atTime(20, 0));
    }

    private static CharacterInput input(
            String at,
            List<SleepNight> nights,
            List<WorkoutInput> sessions,
            List<ReadingInput> readings,
            List<BookInput> books,
            List<FolgaInput> folgas,
            Map<LocalDate, List<String>> plans,
            List<DailyAnswerInput> answers) {
        return new CharacterInput(
                TODAY,
                null,
                List.of(),
                nights,
                List.of(),
                List.of(),
                List.of(),
                sessions,
                readings,
                books,
                List.of(),
                List.of(),
                folgas,
                plans,
                AgendaInput.EMPTY,
                List.of(),
                LocalTime.parse(at),
                answers);
    }

    private static List<DailyQuestion> open(CharacterInput input) {
        return DailyQuestions.open(input, NightScoring.scoreAll(input.sleep(), RULES), RULES);
    }

    private static List<String> asked(List<DailyQuestion> questions) {
        return questions.stream().map(q -> q.habit() + "@" + q.day()).toList();
    }

    @Test
    void asksAboutTheExpectedNightWhenItHasNoRecord() {
        CharacterInput input = input(
                "12:00",
                nights("2026-12-07", "2026-12-08"),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                Map.of(),
                List.of());

        assertThat(asked(open(input))).containsExactly("SLEEP@2026-12-09");
    }

    @Test
    void asksAboutYesterdaysPlannedWorkout() {
        CharacterInput input = input(
                "12:00",
                nights("2026-12-09"),
                List.of(session("2026-12-08")),
                List.of(),
                List.of(),
                List.of(),
                Map.of(d("2026-12-09"), List.of("A")),
                List.of());

        List<DailyQuestion> questions = open(input);

        assertThat(asked(questions)).containsExactly("TRAINING@2026-12-09");
        assertThat(questions.get(0).routine()).isEqualTo("A");
    }

    @Test
    void asksAboutYesterdaysReadingWithTheLastReadBookFirst() {
        CharacterInput input = input(
                "12:00",
                nights("2026-12-09"),
                List.of(),
                List.of(reading("2026-12-05", 1, 20), reading("2026-12-07", 2, 20)),
                List.of(MEDITACOES, SAPIENS),
                List.of(),
                Map.of(),
                List.of());

        List<DailyQuestion> questions = open(input);

        assertThat(asked(questions)).containsExactly("READING@2026-12-09");
        assertThat(questions.get(0).books()).containsExactly(SAPIENS, MEDITACOES);
    }

    @Test
    void asksNothingThatWasNotExpected() {
        CharacterInput unplanned = input(
                "20:00",
                nights("2026-12-09"),
                List.of(session("2026-12-01")),
                List.of(),
                List.of(),
                List.of(),
                Map.of(d("2026-12-08"), List.of("A")),
                List.of());
        CharacterInput noBook = input(
                "20:00",
                nights("2026-12-09"),
                List.of(),
                List.of(),
                List.of(MEDITACOES),
                List.of(),
                Map.of(),
                List.of());

        assertThat(open(unplanned)).isEmpty();
        assertThat(open(noBook)).isEmpty();
    }

    @Test
    void aBookIsInProgressWithinFourteenDaysAndBelowItsTotal() {
        BookInput finished = new BookInput(3, "Curto", KnowledgeArea.HISTORIA, 40);
        CharacterInput input = input(
                "12:00",
                nights("2026-12-09"),
                List.of(),
                List.of(
                        reading("2026-11-26", 1, 20),
                        reading("2026-11-25", 2, 20),
                        reading("2026-12-01", 3, 20),
                        reading("2026-12-02", 3, 20)),
                List.of(MEDITACOES, SAPIENS, finished),
                List.of(),
                Map.of(),
                List.of());

        List<DailyQuestion> questions = open(input);

        assertThat(asked(questions)).containsExactly("READING@2026-12-09");
        assertThat(questions.get(0).books()).containsExactly(MEDITACOES);
    }

    @Test
    void asksAboutTodayFromEighteenUntilTheRollover() {
        List<ReadingInput> readings = List.of(reading("2026-12-08", 1, 20));
        Map<LocalDate, List<String>> plans = Map.of(TODAY, List.of("A"), d("2026-12-09"), List.of("B"));
        List<SleepNight> nights = nights("2026-12-09");
        List<String> evening =
                List.of("TRAINING@2026-12-10", "READING@2026-12-10", "TRAINING@2026-12-09", "READING@2026-12-09");

        assertThat(asked(open(
                        input("18:00", nights, List.of(), readings, List.of(MEDITACOES), List.of(), plans, List.of()))))
                .isEqualTo(evening);
        assertThat(asked(open(
                        input("02:00", nights, List.of(), readings, List.of(MEDITACOES), List.of(), plans, List.of()))))
                .isEqualTo(evening);
        assertThat(asked(open(
                        input("17:59", nights, List.of(), readings, List.of(MEDITACOES), List.of(), plans, List.of()))))
                .containsExactly("TRAINING@2026-12-09", "READING@2026-12-09");
    }

    @Test
    void aRecordAnAnswerOrAFolgaClosesTheQuestion() {
        LocalDate yesterday = d("2026-12-09");
        Map<LocalDate, List<String>> plans = Map.of(yesterday, List.of("A"), d("2026-12-08"), List.of("A"));
        List<ReadingInput> readings = List.of(reading("2026-12-05", 1, 20));
        List<BookInput> books = List.of(MEDITACOES);

        CharacterInput open =
                input("12:00", nights("2026-12-08"), List.of(), readings, books, List.of(), plans, List.of());
        CharacterInput recorded = input(
                "12:00",
                nights("2026-12-08", "2026-12-09"),
                List.of(session("2026-12-09")),
                List.of(reading("2026-12-05", 1, 20), reading("2026-12-09", 1, 5)),
                books,
                List.of(),
                plans,
                List.of());
        CharacterInput answered = input(
                "12:00",
                nights("2026-12-08"),
                List.of(),
                readings,
                books,
                List.of(),
                plans,
                List.of(
                        new DailyAnswerInput(Habit.SLEEP, yesterday),
                        new DailyAnswerInput(Habit.TRAINING, yesterday),
                        new DailyAnswerInput(Habit.READING, yesterday)));
        CharacterInput folgas = input(
                "12:00",
                nights("2026-12-08"),
                List.of(),
                readings,
                books,
                List.of(
                        new FolgaInput(Habit.SLEEP, yesterday),
                        new FolgaInput(Habit.TRAINING, yesterday),
                        new FolgaInput(Habit.READING, yesterday)),
                plans,
                List.of());

        assertThat(asked(open(open))).containsExactly("SLEEP@2026-12-09", "TRAINING@2026-12-09", "READING@2026-12-09");
        assertThat(open(recorded)).isEmpty();
        assertThat(open(answered)).isEmpty();
        assertThat(open(folgas)).isEmpty();
    }

    @Test
    void aNewPlayerIsAskedOnlyAboutTheNight() {
        CharacterInput input = input(
                "20:00",
                List.of(),
                List.of(),
                List.of(),
                List.of(MEDITACOES),
                List.of(),
                Map.of(TODAY, List.of("A"), d("2026-12-09"), List.of("A")),
                List.of());

        assertThat(asked(open(input))).containsExactly("SLEEP@2026-12-09");
    }
}
