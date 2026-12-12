package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The questions still worth a point: what was expected of the night, of a planned workout and of a book in progress,
 * for yesterday all day and for today from the evening until the game day rolls over, that has no record, no negative
 * answer and no folga. Derived on every read, so removing the record that closed a question opens it again.
 */
public final class DailyQuestions {

    private DailyQuestions() {}

    public static List<DailyQuestion> open(CharacterInput input, Map<LocalDate, NightScore> nights, Rules rules) {
        LocalDate today = input.today();
        LocalDate yesterday = today.minusDays(1);
        Set<String> closed = closedKeys(input);
        List<DailyQuestion> todays = new ArrayList<>();
        List<DailyQuestion> yesterdays = new ArrayList<>();
        if (!nights.containsKey(yesterday) && !closed.contains(key(Habit.SLEEP, yesterday))) {
            yesterdays.add(new DailyQuestion(Habit.SLEEP, yesterday, null, List.of()));
        }
        if (hasAnyRecord(input, nights)) {
            Rules.Questions config = rules.questions();
            boolean evening = !input.localTime().isBefore(config.eveningFrom())
                    || input.localTime().isBefore(rules.maturity().dayRollover());
            Map<Long, List<ReadingInput>> byBook = readingsByBook(input);
            Set<LocalDate> workoutDays = new HashSet<>();
            input.sessions().forEach(session -> workoutDays.add(session.day()));
            Set<LocalDate> readingDays = new HashSet<>();
            input.readings().forEach(reading -> readingDays.add(reading.day()));
            if (evening) {
                askAbout(today, input, closed, workoutDays, readingDays, byBook, config, todays);
            }
            askAbout(yesterday, input, closed, workoutDays, readingDays, byBook, config, yesterdays);
        }
        List<DailyQuestion> ordered = new ArrayList<>(todays);
        ordered.addAll(yesterdays);
        return ordered;
    }

    private static void askAbout(
            LocalDate day,
            CharacterInput input,
            Set<String> closed,
            Set<LocalDate> workoutDays,
            Set<LocalDate> readingDays,
            Map<Long, List<ReadingInput>> byBook,
            Rules.Questions config,
            List<DailyQuestion> into) {
        List<String> routines = input.plans().get(day);
        String routine = routines == null ? null : routines.get(0);
        if (routine != null && !workoutDays.contains(day) && !closed.contains(key(Habit.TRAINING, day))) {
            into.add(new DailyQuestion(Habit.TRAINING, day, routine, List.of()));
        }
        if (!readingDays.contains(day) && !closed.contains(key(Habit.READING, day))) {
            List<BookInput> books = inProgress(input.books(), byBook, day, config.inProgressDays());
            if (!books.isEmpty()) {
                into.add(new DailyQuestion(Habit.READING, day, null, books));
            }
        }
    }

    private static boolean hasAnyRecord(CharacterInput input, Map<LocalDate, NightScore> nights) {
        return !nights.isEmpty()
                || !input.legacyNights().isEmpty()
                || !input.checkins().isEmpty()
                || !input.sessions().isEmpty()
                || !input.readings().isEmpty()
                || !input.folgas().isEmpty();
    }

    private static Set<String> closedKeys(CharacterInput input) {
        Set<String> closed = new HashSet<>();
        input.dailyAnswers().forEach(answer -> closed.add(key(answer.habit(), answer.day())));
        input.folgas().forEach(folga -> closed.add(key(folga.habit(), folga.day())));
        return closed;
    }

    private static String key(Habit habit, LocalDate day) {
        return habit + ":" + day;
    }

    private static Map<Long, List<ReadingInput>> readingsByBook(CharacterInput input) {
        Map<Long, List<ReadingInput>> byBook = new HashMap<>();
        input.readings()
                .forEach(reading -> byBook.computeIfAbsent(reading.bookId(), id -> new ArrayList<>())
                        .add(reading));
        return byBook;
    }

    /** Books with a reading in the window up to {@code day} and pages read up to {@code day} below the total. */
    private static List<BookInput> inProgress(
            List<BookInput> books, Map<Long, List<ReadingInput>> byBook, LocalDate day, int windowDays) {
        LocalDate from = day.minusDays(windowDays - 1L);
        Map<Long, LocalDate> lastRead = new HashMap<>();
        List<BookInput> found = new ArrayList<>();
        for (BookInput book : books) {
            List<ReadingInput> readings = byBook.getOrDefault(book.id(), List.of());
            int pages = 0;
            LocalDate last = null;
            for (ReadingInput reading : readings) {
                if (reading.day().isAfter(day)) {
                    continue;
                }
                pages += reading.pages();
                if (last == null || reading.day().isAfter(last)) {
                    last = reading.day();
                }
            }
            if (last != null && !last.isBefore(from) && pages < book.totalPages()) {
                found.add(book);
                lastRead.put(book.id(), last);
            }
        }
        found.sort(Comparator.comparing((BookInput book) -> lastRead.get(book.id()))
                .reversed()
                .thenComparingLong(BookInput::id));
        return found;
    }
}
