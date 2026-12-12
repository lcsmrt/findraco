package com.lcs.daruma.agenda.service;

import com.lcs.daruma.agenda.exception.AgendaExceptions;
import com.lcs.daruma.agenda.model.AgendaHistory;
import com.lcs.daruma.agenda.model.EventRef;
import com.lcs.daruma.agenda.model.ScheduleCommand;
import com.lcs.daruma.agenda.repository.AgendaRepository;
import com.lcs.daruma.agenda.response.AgendaChangeResponse;
import com.lcs.daruma.agenda.response.HabitTimeResponse;
import com.lcs.daruma.character.model.AgendaEngine;
import com.lcs.daruma.character.model.AgendaInput;
import com.lcs.daruma.character.model.AgendaKind;
import com.lcs.daruma.character.model.AgendaOccurrence;
import com.lcs.daruma.character.model.EventInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SeriesInput;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * The agenda of a player: what the engine reads, what Claude schedules (weekly series and single activities, the
 * change of one occurrence or of a series from a date, the habit times) and the training plan written as training
 * events. Every write holds the player's row, so the changes of one player run one after another.
 */
@Service
public class AgendaService {

    private static final int NAME_MAX = 60;
    private static final int KEY_MAX = 64;
    private static final Set<AgendaKind> SCHEDULABLE =
            Set.of(AgendaKind.TRABALHO, AgendaKind.COMPROMISSO, AgendaKind.ESTUDO, AgendaKind.LAZER);
    private static final List<String> DAY_NAMES = List.of("dom", "seg", "ter", "qua", "qui", "sex", "sáb");

    private final PlayerService players;
    private final AgendaRepository agenda;
    private final Clock clock;

    public AgendaService(PlayerService players, AgendaRepository agenda, Clock clock) {
        this.players = players;
        this.agenda = agenda;
        this.clock = clock;
    }

    /** Every series, event and habit time of the player. */
    @DarumaTransactional(readOnly = true)
    public AgendaInput inputOf(long playerId) {
        return new AgendaInput(
                agenda.seriesOf(playerId), agenda.eventsOf(playerId), agenda.habitTimesOf(playerId), Map.of());
    }

    /**
     * The activities planned for {@code day} as the agenda stood when the day began, 00:00 in {@code zone}: what the
     * changes kept up to then left, however it was edited since, each with the time it had then (the habit's when it
     * has none of its own).
     */
    @DarumaTransactional(readOnly = true)
    public List<AgendaOccurrence> planOn(long playerId, LocalDate day, ZoneId zone) {
        AgendaInput asItBegan = new AgendaHistory(agenda.changesOf(playerId))
                .planAt(day.atStartOfDay(zone).toInstant());
        return AgendaEngine.plannedOccurrences(asItBegan, day);
    }

    /** Plans {@code routineCodes} as the day's training events, in that order; none clears the day's training. */
    @DarumaTransactional
    public void planTraining(long playerId, LocalDate day, List<String> routineCodes) {
        agenda.deleteTrainingSingles(playerId, day);
        routineCodes.forEach(code -> agenda.insertTrainingSingle(playerId, day, code));
    }

    /** Schedules a weekly series (weekdays given) or a single activity on one date. */
    @DarumaTransactional
    public AgendaChangeResponse schedule(PlayerRef ref, ScheduleCommand command) {
        return schedule(ref, command, clock.instant());
    }

    @DarumaTransactional
    public AgendaChangeResponse schedule(PlayerRef ref, ScheduleCommand command, Instant now) {
        String name = name(command.name());
        AgendaKind kind = type(command.type());
        LocalTime start = start("inicio", command.start());
        int duration = duration("duracao_min", command.durationMinutes());
        boolean series = !command.weekdays().isEmpty();
        if (series == (command.day() != null)) {
            throw new InvalidValueException(
                    "dias_semana", "Informe dias_semana (toda semana) ou dia (uma data), um dos dois.");
        }
        String key = key(command.idempotencyKey());
        Player player = players.lockForWrite(ref, null, now);
        Optional<AgendaChangeResponse> replay = replay(player.id(), key);
        if (replay.isPresent()) {
            return replay.get();
        }
        if (!series) {
            agenda.insertSingle(player.id(), command.day(), name, kind, start, duration, key);
            return new AgendaChangeResponse(
                    "scheduled",
                    name,
                    kind.label(),
                    null,
                    null,
                    start.toString(),
                    duration,
                    List.of(),
                    command.day(),
                    null,
                    null);
        }
        LocalDate from = command.from() != null ? command.from() : today(player, now);
        long id = agenda.insertSeries(
                player.id(), name, kind, null, command.weekdays(), start, duration, from, null, key);
        return series(id, name, kind, command.weekdays(), start, duration, from, null, "scheduled");
    }

    /**
     * Schedules reading as a weekly series (weekdays given) or on one date; without a time the block takes the habit's,
     * and without a length the habit's or the default.
     */
    @DarumaTransactional
    public AgendaChangeResponse scheduleReading(
            PlayerRef ref,
            Set<DayOfWeek> weekdays,
            @Nullable LocalDate day,
            @Nullable LocalDate from,
            @Nullable LocalTime start,
            @Nullable Integer durationMinutes,
            @Nullable String idempotencyKey) {
        LocalTime time = start == null ? null : start("inicio", start);
        Integer duration = durationMinutes == null ? null : duration("duracao_min", durationMinutes);
        boolean series = !weekdays.isEmpty();
        if (series == (day != null)) {
            throw new InvalidValueException(
                    "dias_semana", "Informe dias_semana (toda semana) ou dia (uma data), um dos dois.");
        }
        String key = key(idempotencyKey);
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        Optional<AgendaChangeResponse> replay = replay(player.id(), key);
        if (replay.isPresent()) {
            return replay.get();
        }
        AgendaKind kind = AgendaKind.LEITURA;
        if (!series) {
            agenda.insertSingle(player.id(), day, null, kind, time, duration, key);
            return new AgendaChangeResponse(
                    "scheduled",
                    kind.label(),
                    kind.label(),
                    null,
                    null,
                    clockOf(time),
                    duration,
                    List.of(),
                    day,
                    null,
                    null);
        }
        LocalDate startsOn = from != null ? from : today(player, now);
        long id = agenda.insertSeries(player.id(), null, kind, null, weekdays, time, duration, startsOn, null, key);
        return series(id, kind.label(), kind, weekdays, time, duration, startsOn, null, "scheduled");
    }

    /**
     * Changes one occurrence (its time or length) or cancels it; the rest of its series stays. The occurrence is a
     * stored event, or the one of a series on a day, which becomes an override.
     */
    @DarumaTransactional
    public AgendaChangeResponse editOccurrence(
            PlayerRef ref, EventRef occurrence, @Nullable LocalTime start, @Nullable Integer duration, boolean cancel) {
        if (start == null && duration == null && !cancel) {
            throw new InvalidValueException("novo_inicio", "Informe novo_inicio, nova_duracao ou cancelar.");
        }
        LocalTime newStart = start == null ? null : start("novo_inicio", start);
        Integer newDuration = duration == null ? null : duration("nova_duracao", duration);
        Player player = players.lockForWrite(ref, null, clock.instant());
        AgendaInput stored = inputOf(player.id());
        if (occurrence.eventId() != null) {
            EventInput event = event(stored, occurrence.eventId());
            requireNotSleep(event.kind());
            return changeEvent(player, event, newStart, newDuration, cancel);
        }
        SeriesInput series = series(stored, occurrence.seriesId());
        requireNotSleep(series.kind());
        LocalDate day = occurrence.day();
        if (day == null) {
            throw new InvalidValueException("dia", "Informe o dia da ocorrência.");
        }
        EventInput override = stored.events().stream()
                .filter(e -> e.seriesId() != null && e.seriesId() == series.id() && day.equals(e.originalDay()))
                .findFirst()
                .orElse(null);
        if (override != null) {
            return changeEvent(player, override, newStart, newDuration, cancel);
        }
        if (!series.occursOn(day)) {
            throw new AgendaExceptions.EventNotFoundException();
        }
        agenda.insertOverride(player.id(), series, day, day, newStart, newDuration, cancel);
        return new AgendaChangeResponse(
                cancel ? "cancelled" : "edited",
                series.kind().titled(series.title(), series.routineCode()),
                series.kind().label(),
                series.id(),
                null,
                clockOf(newStart != null ? newStart : series.start()),
                newDuration != null ? newDuration : series.durationMinutes(),
                List.of(),
                day,
                null,
                null);
    }

    /** Changes a series from {@code from} on: the earlier occurrences keep the old time and length. */
    @DarumaTransactional
    public AgendaChangeResponse editSeriesFrom(
            PlayerRef ref, long seriesId, LocalDate from, @Nullable LocalTime start, @Nullable Integer duration) {
        if (start == null && duration == null) {
            throw new InvalidValueException("novo_inicio", "Informe novo_inicio ou nova_duracao.");
        }
        LocalTime newStart = start == null ? null : start("novo_inicio", start);
        Integer newDuration = duration == null ? null : duration("nova_duracao", duration);
        Player player = players.lockForWrite(ref, null, clock.instant());
        SeriesInput series = series(inputOf(player.id()), seriesId);
        requireNotSleep(series.kind());
        requireRunningOn(series, from);
        long id = series.id();
        LocalDate startsOn = series.startsOn();
        if (!from.isAfter(series.startsOn())) {
            agenda.updateSeries(player.id(), series.id(), newStart, newDuration);
        } else {
            agenda.endSeries(player.id(), series.id(), from.minusDays(1));
            id = agenda.insertSeries(
                    player.id(),
                    series.title(),
                    series.kind(),
                    series.routineCode(),
                    series.weekdays(),
                    newStart != null ? newStart : series.start(),
                    newDuration != null ? newDuration : series.durationMinutes(),
                    from,
                    series.endsOn(),
                    null);
            agenda.handOverOverrides(player.id(), series.id(), id, from);
            startsOn = from;
        }
        return series(
                id,
                series.kind().titled(series.title(), series.routineCode()),
                series.kind(),
                series.weekdays(),
                newStart != null ? newStart : series.start(),
                newDuration != null ? newDuration : series.durationMinutes(),
                startsOn,
                series.endsOn(),
                "edited");
    }

    /**
     * Removes an activity: a single is deleted, a series occurrence is cancelled for its day, and a series with
     * {@code from} ends on the day before it (or goes entirely when it starts on or after {@code from}).
     */
    @DarumaTransactional
    public AgendaChangeResponse remove(PlayerRef ref, EventRef occurrence, @Nullable LocalDate from) {
        if (from == null) {
            AgendaChangeResponse cancelled = editOccurrence(ref, occurrence, null, null, true);
            return cancelled;
        }
        Player player = players.lockForWrite(ref, null, clock.instant());
        SeriesInput series = series(inputOf(player.id()), occurrence.seriesId());
        requireNotSleep(series.kind());
        requireRunningOn(series, from);
        if (!from.isAfter(series.startsOn())) {
            agenda.deleteSeries(player.id(), series.id());
        } else {
            agenda.endSeries(player.id(), series.id(), from.minusDays(1));
        }
        return series(
                series.id(),
                series.kind().titled(series.title(), series.routineCode()),
                series.kind(),
                series.weekdays(),
                series.start(),
                series.durationMinutes(),
                series.startsOn(),
                from.minusDays(1),
                "ended");
    }

    /**
     * Sets the sleep: as a series of the nights of {@code weekdays} from {@code from} (today when null), or for the one
     * night {@code day}, replacing what that night had. {@code sleepAt} before noon starts after midnight.
     */
    @DarumaTransactional
    public AgendaChangeResponse setSleep(
            PlayerRef ref,
            Set<DayOfWeek> weekdays,
            @Nullable LocalDate day,
            @Nullable LocalDate from,
            LocalTime sleepAt,
            int durationMinutes) {
        LocalTime start = start("dormir", sleepAt);
        int duration = duration("duracao_min", durationMinutes);
        boolean series = !weekdays.isEmpty();
        if (series == (day != null)) {
            throw new InvalidValueException(
                    "dias_semana", "Informe dias_semana (toda semana) ou dia (uma noite), um dos dois.");
        }
        Instant now = clock.instant();
        Player player = players.lockForWrite(ref, null, now);
        AgendaKind kind = AgendaKind.SONO;
        if (!series) {
            agenda.deleteSleepNight(player.id(), day);
            agenda.insertSleepNight(player.id(), day, start, duration, false);
            return new AgendaChangeResponse(
                    "scheduled",
                    kind.label(),
                    kind.label(),
                    null,
                    null,
                    start.toString(),
                    duration,
                    List.of(),
                    day,
                    null,
                    null);
        }
        LocalDate startsOn = from != null ? from : today(player, now);
        long id = agenda.insertSeries(
                player.id(), kind.label(), kind, null, weekdays, start, duration, startsOn, null, null);
        return series(id, kind.label(), kind, weekdays, start, duration, startsOn, null, "scheduled");
    }

    /** Drops the sleep of one night; the other nights keep theirs. */
    @DarumaTransactional
    public AgendaChangeResponse removeSleep(PlayerRef ref, LocalDate night) {
        Player player = players.lockForWrite(ref, null, clock.instant());
        agenda.deleteSleepNight(player.id(), night);
        agenda.insertSleepNight(player.id(), night, null, null, true);
        return new AgendaChangeResponse(
                "removed",
                AgendaKind.SONO.label(),
                AgendaKind.SONO.label(),
                null,
                null,
                null,
                null,
                List.of(),
                night,
                null,
                null);
    }

    /** Where a habit's block sits on every day it is planned or scheduled, and how long it lasts when told. */
    @DarumaTransactional
    public HabitTimeResponse setHabitTime(
            PlayerRef ref, Habit habit, LocalTime start, @Nullable Integer durationMinutes) {
        if (AgendaKind.of(habit).isEmpty()) {
            throw new InvalidValueException("habito", "Só treino e leitura têm horário: use treino ou leitura.");
        }
        LocalTime time = start("inicio", start);
        Integer duration = durationMinutes == null ? null : duration("duracao_min", durationMinutes);
        Player player = players.lockForWrite(ref, null, clock.instant());
        agenda.upsertHabitTime(player.id(), habit, time, duration);
        return new HabitTimeResponse(habit.name().toLowerCase(Locale.ROOT), time.toString(), duration);
    }

    private AgendaChangeResponse changeEvent(
            Player player, EventInput event, @Nullable LocalTime start, @Nullable Integer duration, boolean cancel) {
        if (cancel) {
            if (event.seriesId() == null) {
                agenda.deleteEvent(player.id(), event.id());
            } else {
                agenda.cancelEvent(player.id(), event.id());
            }
        } else {
            agenda.updateEvent(player.id(), event.id(), start, duration);
        }
        LocalTime shown = start != null ? start : event.start();
        return new AgendaChangeResponse(
                cancel ? "cancelled" : "edited",
                event.kind().titled(event.title(), event.routineCode()),
                event.kind().label(),
                event.seriesId(),
                cancel && event.seriesId() == null ? null : event.id(),
                clockOf(shown),
                duration != null ? duration : event.durationMinutes(),
                List.of(),
                event.day(),
                null,
                null);
    }

    /** What the first call with this key scheduled, as it answered then; empty for a new key. */
    private Optional<AgendaChangeResponse> replay(long playerId, @Nullable String key) {
        if (key == null) {
            return Optional.empty();
        }
        Optional<SeriesInput> series = agenda.seriesByKey(playerId, key);
        if (series.isPresent()) {
            SeriesInput stored = series.get();
            return Optional.of(series(
                    stored.id(),
                    stored.kind().titled(stored.title(), stored.routineCode()),
                    stored.kind(),
                    stored.weekdays(),
                    stored.start(),
                    stored.durationMinutes(),
                    stored.startsOn(),
                    stored.endsOn(),
                    "scheduled"));
        }
        return agenda.eventByKey(playerId, key)
                .map(event -> new AgendaChangeResponse(
                        "scheduled",
                        event.kind().titled(event.title(), event.routineCode()),
                        event.kind().label(),
                        null,
                        null,
                        clockOf(event.start()),
                        event.durationMinutes(),
                        List.of(),
                        event.day(),
                        null,
                        null));
    }

    private static @Nullable String key(@Nullable String key) {
        if (key != null && (key.isBlank() || key.length() > KEY_MAX)) {
            throw new InvalidValueException("chave", "A chave deve ter de 1 a " + KEY_MAX + " caracteres.");
        }
        return key;
    }

    private static AgendaChangeResponse series(
            long id,
            String title,
            AgendaKind kind,
            Set<DayOfWeek> weekdays,
            @Nullable LocalTime start,
            @Nullable Integer duration,
            LocalDate from,
            @Nullable LocalDate until,
            String action) {
        return new AgendaChangeResponse(
                action,
                title,
                kind.label(),
                id,
                null,
                clockOf(start),
                duration,
                weekdays.stream()
                        .sorted(Comparator.comparingInt(d -> d.getValue() % 7))
                        .map(d -> DAY_NAMES.get(d.getValue() % 7))
                        .toList(),
                null,
                from,
                until);
    }

    private static EventInput event(AgendaInput stored, long id) {
        return stored.events().stream()
                .filter(e -> e.id() == id && !e.cancelled())
                .findFirst()
                .orElseThrow(AgendaExceptions.EventNotFoundException::new);
    }

    private static SeriesInput series(AgendaInput stored, @Nullable Long id) {
        return Stream.ofNullable(id)
                .flatMap(wanted -> stored.series().stream().filter(s -> s.id() == wanted))
                .findFirst()
                .orElseThrow(AgendaExceptions.EventNotFoundException::new);
    }

    /** Sleep has its own tools: it is neither edited nor removed as an event. */
    private static void requireNotSleep(AgendaKind kind) {
        if (kind == AgendaKind.SONO) {
            throw new AgendaExceptions.SleepSeriesRequiredException();
        }
    }

    private static void requireRunningOn(SeriesInput series, LocalDate from) {
        if (series.endsOn() != null && from.isAfter(series.endsOn())) {
            throw new InvalidValueException("a_partir_de", "A série já terminou antes dessa data.");
        }
    }

    private static @Nullable String clockOf(@Nullable LocalTime time) {
        return time == null ? null : time.toString();
    }

    private LocalDate today(Player player, Instant now) {
        return new NightClock(now, player.zone()).gameToday();
    }

    private static String name(String raw) {
        String name = raw.strip();
        if (name.isEmpty() || name.length() > NAME_MAX) {
            throw new InvalidValueException("nome", "Use de 1 a " + NAME_MAX + " caracteres em 'nome'.");
        }
        return name;
    }

    private static AgendaKind type(String word) {
        String wanted = word.strip().toLowerCase(Locale.ROOT);
        return SCHEDULABLE.stream()
                .filter(kind -> kind.label().toLowerCase(Locale.ROOT).equals(wanted))
                .findFirst()
                .orElseThrow(() -> new InvalidValueException(
                        "tipo", "Tipo desconhecido: use Trabalho, Compromisso, Estudo ou Lazer."));
    }

    private static LocalTime start(String field, LocalTime start) {
        int step = Rules.CURRENT.agenda().minuteStep();
        if (start.getMinute() % step != 0 || start.getSecond() != 0 || start.getNano() != 0) {
            throw new InvalidValueException(
                    field, "Use um horário de " + step + " em " + step + " minutos em '" + field + "'.");
        }
        return start;
    }

    private static int duration(String field, int minutes) {
        Rules.Agenda rules = Rules.CURRENT.agenda();
        if (minutes < rules.minDuration() || minutes > rules.maxDuration()) {
            throw new InvalidValueException(
                    field,
                    "Use de " + rules.minDuration() + " a " + rules.maxDuration() + " minutos em '" + field + "'.");
        }
        return minutes;
    }
}
