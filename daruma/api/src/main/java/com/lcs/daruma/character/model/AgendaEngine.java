package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * Lays the agenda out. Pure: the repositories hand over the stored series, events and habit times, and a day's
 * occurrences are expanded from them: each series on its weekdays within its dates, minus the occurrences an override
 * replaced or cancelled, plus the overrides that landed on the day and the single activities. A day is then laid out as
 * blocks with their time and length, done marks, lanes and what they take of the awake window.
 */
public final class AgendaEngine {

    private static final Comparator<AgendaOccurrence> BY_KIND_AND_NAME = Comparator.comparing(AgendaOccurrence::kind)
            .thenComparing(o -> o.routineCode() != null ? o.routineCode() : o.title() != null ? o.title() : "");

    /** A night is set at a time of the evening, or after midnight when the time is before this hour. */
    private static final LocalTime NIGHT_STARTS_AFTER_MIDNIGHT_BEFORE = LocalTime.NOON;

    private AgendaEngine() {}

    /** The activities of {@code day} in start order, those without a time last. */
    public static List<AgendaOccurrence> occurrences(AgendaInput agenda, LocalDate day) {
        List<AgendaOccurrence> found = new ArrayList<>();
        for (SeriesInput series : agenda.series()) {
            if (series.kind() != AgendaKind.SONO && series.occursOn(day) && !replaced(agenda, series, day)) {
                found.add(new AgendaOccurrence(
                        series.id(),
                        null,
                        series.version(),
                        day,
                        series.title(),
                        series.kind(),
                        series.routineCode(),
                        series.start(),
                        series.durationMinutes()));
            }
        }
        for (EventInput event : agenda.events()) {
            if (event.kind() != AgendaKind.SONO && event.day().equals(day) && !event.cancelled()) {
                found.add(new AgendaOccurrence(
                        event.seriesId(),
                        event.id(),
                        event.version(),
                        day,
                        event.title(),
                        event.kind(),
                        event.routineCode(),
                        event.start(),
                        event.durationMinutes()));
            }
        }
        found.sort(Comparator.comparing(
                        (AgendaOccurrence o) -> startOf(agenda, o), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(BY_KIND_AND_NAME));
        return found;
    }

    /**
     * The sleep of the night that starts on {@code night} (the evening's date, as a night is named). Precedence: a
     * single sleep on that night (a cancelled one means no sleep), else the sleep series covering it (the latest
     * started wins), else the sleep derived from the next day's wake target: it ends at that wake target (07:00 when
     * none) and lasts {@link Rules.Sleep#durationFromMinutes()}. Never changed by what was recorded.
     */
    public static Optional<PlannedSleep> sleepOf(
            AgendaInput agenda, Rules rules, LocalDate night, @Nullable LocalTime nextWake) {
        for (EventInput event : agenda.events()) {
            if (event.kind() == AgendaKind.SONO
                    && event.seriesId() == null
                    && event.day().equals(night)) {
                return event.cancelled() || event.start() == null || event.durationMinutes() == null
                        ? Optional.empty()
                        : Optional.of(sleepFrom(
                                night, event.start(), event.durationMinutes(), null, event.id(), event.version()));
            }
        }
        Optional<SeriesInput> series = agenda.series().stream()
                .filter(s -> s.kind() == AgendaKind.SONO && s.occursOn(night))
                .filter(s -> s.start() != null && s.durationMinutes() != null)
                .max(Comparator.comparing(SeriesInput::startsOn).thenComparingLong(SeriesInput::id));
        if (series.isPresent()) {
            SeriesInput found = series.get();
            return Optional.of(
                    sleepFrom(night, found.start(), found.durationMinutes(), found.id(), null, found.version()));
        }
        LocalTime wake = nextWake != null ? nextWake : rules.agenda().defaultWake();
        LocalDateTime end = night.plusDays(1).atTime(wake);
        return Optional.of(new PlannedSleep(end.minusMinutes(rules.sleep().durationFromMinutes()), end, null, null, 0));
    }

    private static PlannedSleep sleepFrom(
            LocalDate night, LocalTime at, int minutes, @Nullable Long seriesId, @Nullable Long eventId, long version) {
        LocalDate startDay = at.isBefore(NIGHT_STARTS_AFTER_MIDNIGHT_BEFORE) ? night.plusDays(1) : night;
        LocalDateTime start = startDay.atTime(at);
        return new PlannedSleep(start, start.plusMinutes(minutes), seriesId, eventId, version);
    }

    /** The routines planned for {@code day}, in start order; an empty list when the day plans none. */
    public static List<String> routinesOn(AgendaInput agenda, LocalDate day) {
        return occurrences(agenda, day).stream()
                .filter(o -> o.kind() == AgendaKind.TREINO && o.routineCode() != null)
                .map(AgendaOccurrence::routineCode)
                .toList();
    }

    /** The routines planned on each day from {@code from} through {@code to}, only for the days that plan any. */
    public static Map<LocalDate, List<String>> plans(AgendaInput agenda, LocalDate from, LocalDate to) {
        Map<LocalDate, List<String>> plans = new TreeMap<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            List<String> routines = routinesOn(agenda, day);
            if (!routines.isEmpty()) {
                plans.put(day, routines);
            }
        }
        return plans;
    }

    /** What the agenda needs to know about {@code day}: the wake targets, the records of the day, today and the week's end. */
    public static AgendaDayFacts factsOf(CharacterInput input, SettingsHistory settings, LocalDate day) {
        return new AgendaDayFacts(
                settings.wakeTarget(day),
                settings.wakeTarget(day.plusDays(1)),
                input.agenda().sessionRoutines().getOrDefault(day, List.of()),
                input.readings().stream().anyMatch(r -> r.day().equals(day)),
                input.today());
    }

    /** The day laid out with the facts the character holds about it. */
    public static DayAgenda dayOf(CharacterInput input, SettingsHistory settings, LocalDate day) {
        return day(input.agenda(), settings.rules(), factsOf(input, settings, day), day);
    }

    /** The day laid out: its blocks, the awake window and what the plan takes of it. */
    public static DayAgenda day(AgendaInput agenda, Rules rules, AgendaDayFacts facts, LocalDate day) {
        Rules.Agenda config = rules.agenda();
        int windowStart = minuteOf(facts.wake() != null ? facts.wake() : config.defaultWake());
        int nextWake = minuteOf(facts.nextWake() != null ? facts.nextWake() : config.defaultWake());
        int windowEnd = Math.max(windowStart, 1440 + nextWake - rules.sleep().durationFromMinutes());

        List<AgendaBlock> blocks = new ArrayList<>();
        List<AgendaOccurrence> occurrences = occurrences(agenda, day);
        boolean[] trained = trainingDone(occurrences, facts.sessions());
        for (int index = 0; index < occurrences.size(); index++) {
            AgendaOccurrence occurrence = occurrences.get(index);
            Integer start = startMinuteOf(agenda, occurrence);
            int duration = durationOf(agenda, rules, occurrence);
            boolean done = trained[index] || (occurrence.kind() == AgendaKind.LEITURA && facts.reading());
            List<LocalDate> moveTo = occurrence.kind().isHabit() && !done && !day.isBefore(facts.today())
                    ? movableDays(day, facts.today(), rules)
                    : List.of();
            boolean movable = !moveTo.isEmpty();
            blocks.add(new AgendaBlock(
                    occurrence.seriesId(),
                    occurrence.eventId(),
                    occurrence.version(),
                    day,
                    titleOf(occurrence),
                    occurrence.kind(),
                    occurrence.routineCode(),
                    start,
                    start == null ? null : start + duration,
                    duration,
                    start == null,
                    done,
                    movable,
                    moveTo,
                    0,
                    1));
        }
        List<AgendaBlock> laidOut = withLanes(blocks);
        int planned = plannedMinutes(laidOut, windowStart, windowEnd);
        int window = windowEnd - windowStart;
        return new DayAgenda(
                day,
                windowStart,
                windowEnd,
                planned,
                Math.max(0, window - planned),
                Math.max(0, planned - window),
                laidOut);
    }

    /**
     * Which occurrences a day's sessions finish: a session with a routine finishes the workout block of that routine;
     * a session without one finishes the first workout block still open, in order.
     */
    private static boolean[] trainingDone(List<AgendaOccurrence> occurrences, List<@Nullable String> sessions) {
        boolean[] done = new boolean[occurrences.size()];
        List<@Nullable String> open = new ArrayList<>(sessions);
        for (int i = 0; i < done.length; i++) {
            AgendaOccurrence block = occurrences.get(i);
            if (block.kind() == AgendaKind.TREINO && block.routineCode() != null && open.remove(block.routineCode())) {
                done[i] = true;
            }
        }
        for (int i = 0; i < done.length; i++) {
            if (occurrences.get(i).kind() == AgendaKind.TREINO && !done[i]) {
                // A session no planned block claimed by its routine (none, or a routine not planned that day) still
                // trains that day: it completes the next open block.
                int session = open.contains(null) ? open.indexOf(null) : (open.isEmpty() ? -1 : 0);
                if (session >= 0) {
                    open.remove(session);
                    done[i] = true;
                }
            }
        }
        return done;
    }

    private static int minuteOf(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private static @Nullable Integer startMinuteOf(AgendaInput agenda, AgendaOccurrence occurrence) {
        LocalTime start = startOf(agenda, occurrence);
        return start == null ? null : minuteOf(start);
    }

    private static String titleOf(AgendaOccurrence occurrence) {
        return occurrence.kind().titled(occurrence.title(), occurrence.routineCode());
    }

    /** Explicit length, else the habit's set length, else the history of the routine (workout) or the default. */
    private static int durationOf(AgendaInput agenda, Rules rules, AgendaOccurrence occurrence) {
        Rules.Agenda config = rules.agenda();
        if (occurrence.durationMinutes() != null) {
            return occurrence.durationMinutes();
        }
        HabitTime habitTime =
                occurrence.kind().habit().map(agenda.habitTimes()::get).orElse(null);
        if (habitTime != null && habitTime.durationMinutes() != null) {
            return habitTime.durationMinutes();
        }
        if (occurrence.kind() == AgendaKind.LEITURA) {
            return config.defaultReadingMinutes();
        }
        if (occurrence.kind() == AgendaKind.TREINO) {
            return workoutMinutes(agenda, config, occurrence.routineCode());
        }
        return config.defaultWorkoutMinutes();
    }

    /** The mean of the routine's last sessions rounded to 5 minutes; the default with none. */
    private static int workoutMinutes(AgendaInput agenda, Rules.Agenda config, @Nullable String routineCode) {
        List<Integer> history =
                routineCode == null ? null : agenda.routineMinutes().get(routineCode);
        if (history == null || history.isEmpty()) {
            return config.defaultWorkoutMinutes();
        }
        List<Integer> last = history.subList(Math.max(0, history.size() - config.historySessions()), history.size());
        double mean = last.stream().mapToInt(Integer::intValue).average().orElseThrow();
        return (int) Math.round(mean / 5) * 5;
    }

    /** A block moves within its own week, from today (or the week's first day, for a later week) to its last day. */
    private static List<LocalDate> movableDays(LocalDate day, LocalDate today, Rules rules) {
        List<LocalDate> days = new ArrayList<>();
        LocalDate weekStart = WeekEngine.weekStartOf(day, rules);
        LocalDate first = weekStart.isAfter(today) ? weekStart : today;
        for (LocalDate candidate = first;
                !candidate.isAfter(weekStart.plusDays(6));
                candidate = candidate.plusDays(1)) {
            if (!candidate.equals(day)) {
                days.add(candidate);
            }
        }
        return days;
    }

    /** Overlapping timed blocks share a cluster; inside it each takes the first lane free at its start. */
    private static List<AgendaBlock> withLanes(List<AgendaBlock> blocks) {
        List<Integer> timed = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            if (!blocks.get(i).untimed()) {
                timed.add(i);
            }
        }
        timed.sort(Comparator.comparing((Integer i) -> blocks.get(i).startMinute()));
        int[] lane = new int[blocks.size()];
        int[] lanes = new int[blocks.size()];
        java.util.Arrays.fill(lanes, 1);
        List<Integer> cluster = new ArrayList<>();
        List<Integer> laneEnds = new ArrayList<>();
        int clusterEnd = Integer.MIN_VALUE;
        for (int index : timed) {
            AgendaBlock block = blocks.get(index);
            if (block.startMinute() >= clusterEnd) {
                closeCluster(cluster, laneEnds, lanes);
                cluster.clear();
                laneEnds.clear();
            }
            int chosen = 0;
            while (chosen < laneEnds.size() && laneEnds.get(chosen) > block.startMinute()) {
                chosen++;
            }
            if (chosen == laneEnds.size()) {
                laneEnds.add(block.endMinute());
            } else {
                laneEnds.set(chosen, block.endMinute());
            }
            lane[index] = chosen;
            cluster.add(index);
            clusterEnd = cluster.size() == 1 ? block.endMinute() : Math.max(clusterEnd, block.endMinute());
        }
        closeCluster(cluster, laneEnds, lanes);
        List<AgendaBlock> result = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            AgendaBlock b = blocks.get(i);
            result.add(new AgendaBlock(
                    b.seriesId(),
                    b.eventId(),
                    b.version(),
                    b.day(),
                    b.title(),
                    b.kind(),
                    b.routineCode(),
                    b.startMinute(),
                    b.endMinute(),
                    b.durationMinutes(),
                    b.untimed(),
                    b.done(),
                    b.movable(),
                    b.movableDays(),
                    lane[i],
                    lanes[i]));
        }
        return result;
    }

    private static void closeCluster(List<Integer> cluster, List<Integer> laneEnds, int[] lanes) {
        cluster.forEach(i -> lanes[i] = laneEnds.size());
    }

    /** The union of the timed blocks clipped to the window, plus every untimed block in full. */
    private static int plannedMinutes(List<AgendaBlock> blocks, int windowStart, int windowEnd) {
        int planned = blocks.stream()
                .filter(AgendaBlock::untimed)
                .mapToInt(AgendaBlock::durationMinutes)
                .sum();
        List<AgendaBlock> timed = blocks.stream()
                .filter(b -> !b.untimed())
                .sorted(Comparator.comparing(AgendaBlock::startMinute))
                .toList();
        int coveredUntil = windowStart;
        for (AgendaBlock block : timed) {
            int from = Math.max(Math.max(block.startMinute(), windowStart), coveredUntil);
            int to = Math.min(block.endMinute(), windowEnd);
            if (to > from) {
                planned += to - from;
                coveredUntil = to;
            }
        }
        return planned;
    }

    /** The time of the block: its own, else the habit's, else none. */
    static @Nullable LocalTime startOf(AgendaInput agenda, AgendaOccurrence occurrence) {
        if (occurrence.start() != null) {
            return occurrence.start();
        }
        return occurrence
                .kind()
                .habit()
                .map(agenda.habitTimes()::get)
                .map(HabitTime::start)
                .orElse(null);
    }

    private static boolean replaced(AgendaInput agenda, SeriesInput series, LocalDate day) {
        return agenda.events().stream()
                .anyMatch(e -> e.seriesId() != null && e.seriesId() == series.id() && day.equals(e.originalDay()));
    }
}
