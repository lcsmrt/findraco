package com.lcs.daruma.character.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class AgendaEngineTest {

    private static final Rules RULES = Rules.CURRENT;
    /** A Friday of the game week Sunday 2026-12-06 to Saturday 2026-12-12. */
    private static final LocalDate FRIDAY = LocalDate.parse("2026-12-11");

    private static final LocalDate SATURDAY = LocalDate.parse("2026-12-12");

    private static LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    private static AgendaInput agenda(
            List<SeriesInput> series,
            List<EventInput> events,
            Map<Habit, HabitTime> habitTimes,
            Map<String, List<Integer>> routineMinutes) {
        return new AgendaInput(series, events, habitTimes, routineMinutes);
    }

    private static AgendaInput events(EventInput... events) {
        return agenda(List.of(), List.of(events), Map.of(), Map.of());
    }

    private static EventInput single(
            long id,
            LocalDate day,
            @Nullable String title,
            AgendaKind kind,
            @Nullable String routine,
            @Nullable String start,
            @Nullable Integer minutes) {
        return new EventInput(
                id,
                null,
                null,
                day,
                title,
                kind,
                routine,
                start == null ? null : LocalTime.parse(start),
                minutes,
                false,
                0);
    }

    private static EventInput workout(long id, LocalDate day, String routine, @Nullable String start) {
        return single(id, day, null, AgendaKind.TREINO, routine, start, null);
    }

    private static SeriesInput series(
            long id, AgendaKind kind, EnumSet<DayOfWeek> weekdays, String start, int minutes, LocalDate startsOn) {
        return new SeriesInput(
                id, kind.label(), kind, null, weekdays, LocalTime.parse(start), minutes, startsOn, null, 0);
    }

    private static AgendaDayFacts facts(int sessions, boolean reading, LocalDate today) {
        return facts(java.util.Collections.nCopies(sessions, null), reading, today);
    }

    private static AgendaDayFacts facts(List<@Nullable String> sessions, boolean reading, LocalDate today) {
        return new AgendaDayFacts(
                LocalTime.of(7, 0), LocalTime.of(7, 0), sessions, reading, today, today.atTime(12, 0));
    }

    /** Facts of a day judged as {@code today} at {@code now}, with the given wake targets. */
    private static AgendaDayFacts factsAt(
            LocalDate today, String now, @Nullable String wake, @Nullable String nextWake) {
        return new AgendaDayFacts(
                wake == null ? null : LocalTime.parse(wake),
                nextWake == null ? null : LocalTime.parse(nextWake),
                List.of(),
                false,
                today,
                today.atTime(LocalTime.parse(now)));
    }

    /** The day as the engine lays it out, without the sleep blocks (their own tests ask for them). */
    private static DayAgenda day(AgendaInput agenda, AgendaDayFacts facts, LocalDate day) {
        DayAgenda full = full(agenda, facts, day);
        return new DayAgenda(
                full.day(),
                full.plannedMinutes(),
                full.freeMinutes(),
                full.overMinutes(),
                full.clash(),
                full.blocks().stream().filter(b -> b.kind() != AgendaKind.SONO).toList());
    }

    private static DayAgenda full(AgendaInput agenda, AgendaDayFacts facts, LocalDate day) {
        return AgendaEngine.day(agenda, RULES, facts, day);
    }

    private static AgendaBlock block(DayAgenda day, AgendaKind kind) {
        return day.blocks().stream().filter(b -> b.kind() == kind).findFirst().orElseThrow();
    }

    @Test
    void sleepIsDerivedFromTheNextWakeTarget() {
        PlannedSleep sevenOclock = AgendaEngine.sleepOf(AgendaInput.EMPTY, RULES, FRIDAY, LocalTime.of(7, 0))
                .orElseThrow();
        PlannedSleep sixOclock = AgendaEngine.sleepOf(AgendaInput.EMPTY, RULES, FRIDAY, LocalTime.of(6, 0))
                .orElseThrow();
        PlannedSleep noTarget =
                AgendaEngine.sleepOf(AgendaInput.EMPTY, RULES, FRIDAY, null).orElseThrow();

        assertThat(sevenOclock.start()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T00:00"));
        assertThat(sevenOclock.end()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T07:00"));
        assertThat(sixOclock.start()).isEqualTo(java.time.LocalDateTime.parse("2026-12-11T23:00"));
        assertThat(sixOclock.end()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T06:00"));
        assertThat(noTarget.start()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T00:00"));
        assertThat(noTarget.end()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T07:00"));
    }

    @Test
    void habitBlocksTakeTheHabitTime() {
        EventInput training = workout(1, FRIDAY, "B", null);
        EventInput reading = single(2, FRIDAY, null, AgendaKind.LEITURA, null, null, null);
        EventInput ownTime = workout(3, FRIDAY, "C", "06:00");
        Map<Habit, HabitTime> times = Map.of(
                Habit.TRAINING, new HabitTime(LocalTime.of(18, 30), null),
                Habit.READING, new HabitTime(LocalTime.of(22, 0), null));

        DayAgenda withTimes = day(
                agenda(List.of(), List.of(training, reading, ownTime), times, Map.of()),
                facts(0, false, FRIDAY),
                FRIDAY);
        DayAgenda withoutTimes =
                day(agenda(List.of(), List.of(training, reading), Map.of(), Map.of()), facts(0, false, FRIDAY), FRIDAY);

        assertThat(withTimes.blocks())
                .extracting(AgendaBlock::title, AgendaBlock::startMinute, AgendaBlock::untimed)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Treino C", 360, false),
                        org.assertj.core.groups.Tuple.tuple("Treino B", 1110, false),
                        org.assertj.core.groups.Tuple.tuple("Leitura", 1320, false));
        assertThat(withoutTimes.blocks())
                .extracting(AgendaBlock::title, AgendaBlock::startMinute, AgendaBlock::untimed)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Treino B", null, true),
                        org.assertj.core.groups.Tuple.tuple("Leitura", null, true));
    }

    @Test
    void workoutDurationIsTheMeanOfTheLastFiveSessions() {
        Map<String, List<Integer>> history = Map.of(
                "B", List.of(100, 60, 70, 70, 80, 70),
                "D", List.of(40, 65, 65, 70, 70, 65),
                "E", List.of(70, 65, 70, 70, 65));
        AgendaInput agenda = agenda(
                List.of(),
                List.of(
                        workout(1, FRIDAY, "B", "18:30"),
                        workout(2, FRIDAY, "C", "07:00"),
                        workout(3, FRIDAY, "D", "12:00"),
                        workout(4, FRIDAY, "E", "15:00")),
                Map.of(),
                history);

        DayAgenda day = day(agenda, facts(0, false, FRIDAY), FRIDAY);

        assertThat(day.blocks())
                .extracting(AgendaBlock::routineCode, AgendaBlock::durationMinutes, AgendaBlock::endMinute)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("C", 60, 480),
                        org.assertj.core.groups.Tuple.tuple("D", 65, 785),
                        org.assertj.core.groups.Tuple.tuple("E", 70, 970),
                        org.assertj.core.groups.Tuple.tuple("B", 70, 1180));
    }

    @Test
    void readingTakesThirtyMinutesUnlessSet() {
        EventInput plain = single(1, FRIDAY, null, AgendaKind.LEITURA, null, "22:00", null);
        EventInput set = single(2, SATURDAY, null, AgendaKind.LEITURA, null, "22:00", 45);

        DayAgenda friday = day(events(plain, set), facts(0, false, FRIDAY), FRIDAY);
        DayAgenda saturday = day(events(plain, set), facts(0, false, FRIDAY), SATURDAY);

        assertThat(block(friday, AgendaKind.LEITURA).durationMinutes()).isEqualTo(30);
        assertThat(block(saturday, AgendaKind.LEITURA).durationMinutes()).isEqualTo(45);
    }

    @Test
    void readingShowsOnlyWhenScheduled() {
        SeriesInput weekdaysReading = new SeriesInput(
                1,
                null,
                AgendaKind.LEITURA,
                null,
                EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                LocalTime.of(22, 0),
                null,
                d("2026-12-01"),
                null,
                0);
        EventInput thursdayOnly = single(2, d("2026-12-10"), null, AgendaKind.LEITURA, null, "21:00", null);
        AgendaInput agenda = agenda(List.of(weekdaysReading), List.of(thursdayOnly), Map.of(), Map.of());
        AgendaDayFacts facts = facts(0, false, d("2026-12-07"));

        List<String> shown = List.of("2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11").stream()
                .filter(date ->
                        day(agenda, facts, d(date)).blocks().stream().anyMatch(b -> b.kind() == AgendaKind.LEITURA))
                .toList();

        assertThat(shown).containsExactly("2026-12-07", "2026-12-09", "2026-12-10");
    }

    @Test
    void aDurationSetByThePlayerWins() {
        Map<String, List<Integer>> history = Map.of("B", List.of(70, 70, 70));
        EventInput own =
                new EventInput(1, null, null, FRIDAY, null, AgendaKind.TREINO, "B", LocalTime.of(18, 30), 90, false, 0);
        EventInput habitSet = workout(2, SATURDAY, "B", null);
        Map<Habit, HabitTime> times = Map.of(Habit.TRAINING, new HabitTime(LocalTime.of(18, 30), 80));

        DayAgenda ownDay = day(agenda(List.of(), List.of(own), Map.of(), history), facts(0, false, FRIDAY), FRIDAY);
        DayAgenda habitDay =
                day(agenda(List.of(), List.of(habitSet), times, history), facts(0, false, FRIDAY), SATURDAY);

        assertThat(block(ownDay, AgendaKind.TREINO).durationMinutes()).isEqualTo(90);
        assertThat(block(habitDay, AgendaKind.TREINO).durationMinutes()).isEqualTo(80);
    }

    /** A Monday before the Friday under test: the Friday is a future day, so its free time counts the whole day. */
    private static final LocalDate MONDAY = d("2026-12-07");

    @Test
    void freeTimeIsTheDayMinusEveryBlock() {
        EventInput work = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 540);
        EventInput workout = single(2, FRIDAY, null, AgendaKind.TREINO, "B", "18:30", 70);
        EventInput reading = single(3, FRIDAY, null, AgendaKind.LEITURA, null, null, 30);
        EventInput inside = single(4, FRIDAY, "Reunião", AgendaKind.COMPROMISSO, null, "10:00", 60);
        EventInput pastTheEnd = single(5, FRIDAY, "Jantar", AgendaKind.LAZER, null, "23:30", 60);
        AgendaDayFacts facts = facts(0, false, MONDAY);

        DayAgenda base = full(events(work, workout, reading), facts, FRIDAY);
        DayAgenda overlapping = full(events(work, workout, reading, inside), facts, FRIDAY);
        DayAgenda late = full(events(work, workout, reading, pastTheEnd), facts, FRIDAY);

        // Sono 00:00-07:00 (420) + Trabalho (540) + Treino (70) + Leitura without a time (30): 1060 of 1440.
        assertThat(base.plannedMinutes()).isEqualTo(1060);
        assertThat(base.freeMinutes()).isEqualTo(380);
        assertThat(base.overMinutes()).isZero();
        // A block inside another is counted once.
        assertThat(overlapping.plannedMinutes()).isEqualTo(1060);
        assertThat(overlapping.freeMinutes()).isEqualTo(380);
        // A block past midnight counts only its part of the day: 30 of Jantar's 60 minutes.
        assertThat(late.plannedMinutes()).isEqualTo(1090);
        assertThat(late.freeMinutes()).isEqualTo(350);
    }

    @Test
    void anOverloadedDayReportsHowMuchPassesTheDay() {
        EventInput all = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "07:00", 960);
        EventInput untimed = single(2, FRIDAY, null, AgendaKind.TREINO, "A", null, 120);

        DayAgenda day = full(events(all, untimed), facts(0, false, MONDAY), FRIDAY);

        // Sono 00:00-07:00 (420) + Trabalho 07:00-23:00 (960) + 120 untimed = 1500 of 1440.
        assertThat(day.plannedMinutes()).isEqualTo(1500);
        assertThat(day.freeMinutes()).isZero();
        assertThat(day.overMinutes()).isEqualTo(60);
    }

    @Test
    void aBlockAcrossMidnightCountsItsPartOnEachDay() {
        EventInput shift = single(1, FRIDAY, "Plantão", AgendaKind.TRABALHO, null, "22:00", 240);
        AgendaInput agenda = events(shift);
        AgendaDayFacts facts = facts(0, false, MONDAY);

        DayAgenda friday = full(agenda, facts, FRIDAY);
        DayAgenda saturday = full(agenda, facts, SATURDAY);

        AgendaBlock first = friday.blocks().stream()
                .filter(b -> b.kind() == AgendaKind.TRABALHO)
                .findFirst()
                .orElseThrow();
        AgendaBlock second = saturday.blocks().stream()
                .filter(b -> b.kind() == AgendaKind.TRABALHO)
                .findFirst()
                .orElseThrow();
        assertThat(first.startMinute()).isEqualTo(1320);
        assertThat(first.endMinute()).isEqualTo(1440);
        assertThat(first.durationMinutes()).isEqualTo(120);
        assertThat(first.continuesNext()).isTrue();
        assertThat(first.fromPrevious()).isFalse();
        assertThat(second.startMinute()).isZero();
        assertThat(second.endMinute()).isEqualTo(120);
        assertThat(second.durationMinutes()).isEqualTo(120);
        assertThat(second.fromPrevious()).isTrue();
        assertThat(second.continuesNext()).isFalse();
        assertThat(second.day()).isEqualTo(FRIDAY);
        assertThat(second.fullStart()).isEqualTo(java.time.LocalDateTime.parse("2026-12-11T22:00"));
        assertThat(second.fullEnd()).isEqualTo(java.time.LocalDateTime.parse("2026-12-12T02:00"));
        // Friday: Sono of Thursday's night (420) + 120 of the shift; the night of Friday starts after midnight.
        assertThat(friday.plannedMinutes()).isEqualTo(540);
        assertThat(friday.freeMinutes()).isEqualTo(900);
        // Saturday with wake 10:00 sleeps 03:00-10:00, clear of the shift's 00:00-02:00: both count, 120 + 420.
        AgendaDayFacts lateWake = new AgendaDayFacts(
                LocalTime.of(10, 0), LocalTime.of(7, 0), List.of(), false, MONDAY, MONDAY.atTime(12, 0));
        DayAgenda lateSaturday = full(agenda, lateWake, SATURDAY);
        assertThat(lateSaturday.plannedMinutes()).isEqualTo(540);
        assertThat(lateSaturday.freeMinutes()).isEqualTo(900);
        // With the usual wake the sleep swallows the part: only 420 count.
        assertThat(saturday.plannedMinutes()).isEqualTo(420);
    }

    @Test
    void aFinishedBlockAcrossMidnightIsDoneOnBothDays() {
        EventInput workout = single(1, FRIDAY, null, AgendaKind.TREINO, "B", "23:00", 120);
        AgendaInput agenda = events(workout);
        AgendaDayFacts fridayFacts = new AgendaDayFacts(
                LocalTime.of(7, 0),
                LocalTime.of(7, 0),
                java.util.Arrays.asList("B"),
                false,
                MONDAY,
                MONDAY.atTime(12, 0));
        AgendaDayFacts saturdayFacts = new AgendaDayFacts(
                LocalTime.of(7, 0),
                LocalTime.of(7, 0),
                List.of(),
                false,
                MONDAY,
                MONDAY.atTime(12, 0),
                java.util.Arrays.asList("B"),
                false);

        AgendaBlock first = block(full(agenda, fridayFacts, FRIDAY), AgendaKind.TREINO);
        AgendaBlock second = block(full(agenda, saturdayFacts, SATURDAY), AgendaKind.TREINO);
        AgendaBlock notDone = block(full(agenda, facts(0, false, MONDAY), SATURDAY), AgendaKind.TREINO);

        assertThat(first.done()).isTrue();
        assertThat(second.fromPrevious()).isTrue();
        assertThat(second.done()).isTrue();
        assertThat(notDone.done()).isFalse();
    }

    @Test
    void todayCountsFromNow() {
        EventInput past = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 540);
        AgendaDayFacts facts = factsAt(FRIDAY, "20:00", "07:00", "06:00");

        DayAgenda nothingElse = full(AgendaInput.EMPTY, facts, FRIDAY);
        DayAgenda withPastBlock = full(events(past), facts, FRIDAY);

        // 20:00 to midnight is 240 minutes, minus the sleep that starts at 23:00 (60).
        assertThat(nothingElse.freeMinutes()).isEqualTo(180);
        assertThat(withPastBlock.freeMinutes()).isEqualTo(180);
    }

    @Test
    void todayLeavesOutADoneUntimedBlock() {
        EventInput reading = single(1, FRIDAY, null, AgendaKind.LEITURA, null, null, 30);
        AgendaDayFacts lateAndDone = new AgendaDayFacts(
                LocalTime.of(7, 0), LocalTime.of(7, 0), List.of(), true, FRIDAY, FRIDAY.atTime(23, 45));
        AgendaDayFacts lateAndOpen = new AgendaDayFacts(
                LocalTime.of(7, 0), LocalTime.of(7, 0), List.of(), false, FRIDAY, FRIDAY.atTime(23, 45));

        DayAgenda done = full(events(reading), lateAndDone, FRIDAY);
        DayAgenda open = full(events(reading), lateAndOpen, FRIDAY);

        // 15 minutes to midnight: the done reading needs none of them, the open one does not fit.
        assertThat(done.freeMinutes()).isEqualTo(15);
        assertThat(done.overMinutes()).isZero();
        assertThat(open.freeMinutes()).isZero();
        assertThat(open.overMinutes()).isEqualTo(15);
    }

    @Test
    void aPastDayHasNoFreeTime() {
        EventInput work = single(1, FRIDAY.minusDays(1), "Trabalho", AgendaKind.TRABALHO, null, "07:00", 960);
        EventInput untimed = single(2, FRIDAY.minusDays(1), null, AgendaKind.TREINO, "A", null, 120);

        // Overloaded: 420 sleep + 960 timed + 120 untimed is 1500 of 1440, yet a past day reports neither number.
        DayAgenda thursday = full(events(work, untimed), facts(0, false, FRIDAY), FRIDAY.minusDays(1));

        assertThat(thursday.plannedMinutes()).isEqualTo(1500);
        assertThat(thursday.freeMinutes()).isNull();
        assertThat(thursday.overMinutes()).isZero();
        assertThat(thursday.blocks()).extracting(AgendaBlock::title).contains("Trabalho");
    }

    @Test
    void overlappingBlocksBothClash() {
        EventInput work = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 540);
        EventInput appointment = single(2, FRIDAY, "Consulta", AgendaKind.COMPROMISSO, null, "17:00", 90);
        EventInput leisure = single(3, FRIDAY, "Lazer", AgendaKind.LAZER, null, "19:00", 60);

        DayAgenda friday = full(events(work, appointment, leisure), facts(0, false, MONDAY), FRIDAY);

        assertThat(friday.clash()).isTrue();
        assertThat(friday.blocks())
                .extracting(AgendaBlock::title, AgendaBlock::clash)
                .containsExactlyInAnyOrder(
                        org.assertj.core.groups.Tuple.tuple("Sono", false),
                        org.assertj.core.groups.Tuple.tuple("Trabalho", true),
                        org.assertj.core.groups.Tuple.tuple("Consulta", true),
                        org.assertj.core.groups.Tuple.tuple("Lazer", false));
    }

    @Test
    void touchingBlocksDoNotClash() {
        EventInput work = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "07:00", 180);
        EventInput appointment = single(2, FRIDAY, "Consulta", AgendaKind.COMPROMISSO, null, "10:00", 60);

        DayAgenda friday = full(events(work, appointment), facts(0, false, MONDAY), FRIDAY);

        // Sono ends at 07:00 where Trabalho begins, and Trabalho ends at 10:00 where Consulta begins.
        assertThat(friday.blocks()).hasSize(3);
        assertThat(friday.clash()).isFalse();
        assertThat(friday.blocks()).extracting(AgendaBlock::clash).containsOnly(false);
    }

    @Test
    void aBlockEndingAtMidnightStaysOnItsDay() {
        EventInput dinner = single(1, FRIDAY, "Jantar", AgendaKind.LAZER, null, "22:00", 120);
        AgendaInput agenda = events(dinner);
        AgendaDayFacts facts = facts(0, false, MONDAY);

        AgendaBlock onFriday = block(full(agenda, facts, FRIDAY), AgendaKind.LAZER);

        assertThat(onFriday.endMinute()).isEqualTo(1440);
        assertThat(onFriday.continuesNext()).isFalse();
        assertThat(full(agenda, facts, SATURDAY).blocks())
                .extracting(AgendaBlock::kind)
                .doesNotContain(AgendaKind.LAZER);
    }

    @Test
    void sleepPiecesTouchingDoNotClash() {
        // Thursday's night runs 22:00 to 14:00 (16 hours) and Friday's starts at 14:00: two pieces of Friday that
        // touch.
        EventInput thursdayNight = single(1, FRIDAY.minusDays(1), "Sono", AgendaKind.SONO, null, "22:00", 960);
        EventInput fridayNight = single(2, FRIDAY, "Sono", AgendaKind.SONO, null, "14:00", 420);

        DayAgenda friday = full(events(thursdayNight, fridayNight), facts(0, false, MONDAY), FRIDAY);

        assertThat(friday.blocks())
                .extracting(AgendaBlock::startMinute, AgendaBlock::endMinute)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(0, 840), org.assertj.core.groups.Tuple.tuple(840, 1260));
        assertThat(friday.clash()).isFalse();
    }

    @Test
    void todayAfterEveryBlockIsTheRestOfTheDay() {
        EventInput work = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 540);

        DayAgenda today = full(events(work), factsAt(FRIDAY, "20:00", "07:00", "07:00"), FRIDAY);

        assertThat(today.freeMinutes()).isEqualTo(240);
    }

    @Test
    void aHabitBlockIsDoneWhenRecorded() {
        EventInput morning = workout(1, FRIDAY, "A", "08:00");
        EventInput evening = workout(2, FRIDAY, "B", "18:00");
        EventInput reading = single(3, FRIDAY, null, AgendaKind.LEITURA, null, "22:00", null);
        AgendaInput agenda = events(morning, evening, reading);

        assertThat(done(day(agenda, facts(0, false, FRIDAY), FRIDAY))).containsExactly(false, false, false);
        assertThat(done(day(agenda, facts(1, false, FRIDAY), FRIDAY))).containsExactly(true, false, false);
        assertThat(done(day(agenda, facts(2, true, FRIDAY), FRIDAY))).containsExactly(true, true, true);
        assertThat(done(day(agenda, facts(java.util.Arrays.asList("B"), false, FRIDAY), FRIDAY)))
                .containsExactly(false, true, false);
        assertThat(done(day(agenda, facts(java.util.Arrays.asList("B", null), false, FRIDAY), FRIDAY)))
                .containsExactly(true, true, false);
        // A routine not planned that day still trains: C completes the first open block, and the block stops moving.
        DayAgenda unplanned = day(agenda, facts(java.util.Arrays.asList("C"), false, FRIDAY), FRIDAY);
        assertThat(done(unplanned)).containsExactly(true, false, false);
        assertThat(unplanned.blocks().get(0).movable()).isFalse();
    }

    private static List<Boolean> done(DayAgenda day) {
        return day.blocks().stream().map(AgendaBlock::done).toList();
    }

    @Test
    void overlappingBlocksShareLanes() {
        EventInput work = single(1, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 60);
        EventInput meeting = single(2, FRIDAY, "Reunião", AgendaKind.COMPROMISSO, null, "09:30", 60);
        EventInput later = single(3, FRIDAY, "Lazer", AgendaKind.LAZER, null, "11:00", 60);

        DayAgenda day = day(events(work, meeting, later), facts(0, false, FRIDAY), FRIDAY);

        assertThat(day.blocks())
                .extracting(AgendaBlock::title, AgendaBlock::lane, AgendaBlock::lanes)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Trabalho", 0, 2),
                        org.assertj.core.groups.Tuple.tuple("Reunião", 1, 2),
                        org.assertj.core.groups.Tuple.tuple("Lazer", 0, 1));
    }

    @Test
    void movableDaysRunFromTodayToSaturday() {
        LocalDate wednesday = d("2026-12-09");
        AgendaDayFacts facts = facts(0, false, wednesday);
        EventInput future = workout(1, FRIDAY, "B", "18:30");
        EventInput past = workout(2, d("2026-12-07"), "A", "18:30");
        EventInput work = single(3, FRIDAY, "Trabalho", AgendaKind.TRABALHO, null, "09:00", 60);
        EventInput nextWeek = workout(4, d("2026-12-14"), "A", "18:30");
        EventInput todays = workout(5, wednesday, "C", "18:30");
        AgendaInput agenda = events(future, past, work, nextWeek, todays);

        DayAgenda friday = day(agenda, facts, FRIDAY);
        DayAgenda monday = day(agenda, facts, d("2026-12-07"));
        DayAgenda following = day(agenda, facts, d("2026-12-14"));
        DayAgenda today = day(agenda, facts, wednesday);
        DayAgenda doneToday = day(agenda, facts(1, false, wednesday), wednesday);

        assertThat(block(friday, AgendaKind.TREINO).movable()).isTrue();
        assertThat(block(friday, AgendaKind.TREINO).movableDays())
                .containsExactly(wednesday, d("2026-12-10"), SATURDAY);
        assertThat(block(friday, AgendaKind.TRABALHO).movable()).isFalse();
        assertThat(block(monday, AgendaKind.TREINO).movable()).isFalse();
        // A later week's block moves within its own week, Sunday 13/12 to Saturday 19/12.
        assertThat(block(following, AgendaKind.TREINO).movableDays())
                .containsExactly(
                        d("2026-12-13"),
                        d("2026-12-15"),
                        d("2026-12-16"),
                        d("2026-12-17"),
                        d("2026-12-18"),
                        d("2026-12-19"));
        assertThat(block(today, AgendaKind.TREINO).movableDays()).containsExactly(d("2026-12-10"), FRIDAY, SATURDAY);
        assertThat(block(doneToday, AgendaKind.TREINO).movable()).isFalse();
        assertThat(block(doneToday, AgendaKind.TREINO).movableDays()).isEmpty();
        EventInput lastDay = workout(6, SATURDAY, "A", "18:30");
        AgendaBlock saturday = block(day(events(lastDay), facts, SATURDAY), AgendaKind.TREINO);
        assertThat(saturday.movableDays()).containsExactly(wednesday, d("2026-12-10"), FRIDAY);
        AgendaDayFacts onSaturday = facts(0, false, SATURDAY);
        AgendaBlock noWhere = block(day(events(lastDay), onSaturday, SATURDAY), AgendaKind.TREINO);
        assertThat(noWhere.movableDays()).isEmpty();
        assertThat(noWhere.movable()).isFalse();
    }

    @Test
    void aSeriesShowsFromItsStartDate() {
        SeriesInput work = series(
                1,
                AgendaKind.TRABALHO,
                EnumSet.of(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
                "09:00",
                540,
                d("2026-12-09"));
        AgendaInput agenda = agenda(List.of(work), List.of(), Map.of(), Map.of());

        List<String> shown = List.of(
                        "2026-12-07",
                        "2026-12-08",
                        "2026-12-09",
                        "2026-12-10",
                        "2026-12-11",
                        "2026-12-12",
                        "2026-12-14")
                .stream()
                .filter(date -> !AgendaEngine.occurrences(agenda, d(date)).isEmpty())
                .toList();

        assertThat(shown).containsExactly("2026-12-09", "2026-12-10", "2026-12-11", "2026-12-14");
    }
}
