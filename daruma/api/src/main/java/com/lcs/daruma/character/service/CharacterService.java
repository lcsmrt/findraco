package com.lcs.daruma.character.service;

import com.lcs.daruma.agenda.service.AgendaService;
import com.lcs.daruma.character.model.AgendaEngine;
import com.lcs.daruma.character.model.AgendaInput;
import com.lcs.daruma.character.model.CharacterEngine;
import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.ProfileInput;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.WeekEngine;
import com.lcs.daruma.character.repository.DailyAnswerRepository;
import com.lcs.daruma.character.repository.FocusRepository;
import com.lcs.daruma.character.repository.FolgaUseRepository;
import com.lcs.daruma.character.response.HomeResponse;
import com.lcs.daruma.character.response.SheetResponse;
import com.lcs.daruma.character.response.WeekResponse;
import com.lcs.daruma.checkin.service.CheckinService;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.NightFactService;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.Profile;
import com.lcs.daruma.profile.service.MeasurementService;
import com.lcs.daruma.profile.service.ProfileService;
import com.lcs.daruma.reading.service.ReadingService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import com.lcs.daruma.sleep.service.SleepService;
import com.lcs.daruma.training.model.StoredWorkout;
import com.lcs.daruma.training.service.TrainingConfigService;
import com.lcs.daruma.training.service.WorkoutService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Derives the character from the stored facts on every read: loads each kind of effective fact once, runs the pure
 * engine once and hands the state to the screens' and tools' read models. A read never writes, and a player nobody
 * wrote for yet gets the empty character.
 */
@Service
public class CharacterService {

    private final PlayerService players;
    private final SleepService sleep;
    private final CheckinService checkins;
    private final WorkoutService workouts;
    private final ReadingService readings;
    private final MeasurementService measurements;
    private final ProfileService profiles;
    private final TrainingConfigService training;
    private final AgendaService agendas;
    private final NightFactService legacyNights;
    private final FolgaUseRepository folgas;
    private final FocusRepository focus;
    private final DailyAnswerRepository dailyAnswers;
    private final Clock clock;

    public CharacterService(
            PlayerService players,
            SleepService sleep,
            CheckinService checkins,
            WorkoutService workouts,
            ReadingService readings,
            MeasurementService measurements,
            ProfileService profiles,
            TrainingConfigService training,
            AgendaService agendas,
            NightFactService legacyNights,
            FolgaUseRepository folgas,
            FocusRepository focus,
            DailyAnswerRepository dailyAnswers,
            Clock clock) {
        this.players = players;
        this.sleep = sleep;
        this.checkins = checkins;
        this.workouts = workouts;
        this.readings = readings;
        this.measurements = measurements;
        this.profiles = profiles;
        this.training = training;
        this.agendas = agendas;
        this.legacyNights = legacyNights;
        this.folgas = folgas;
        this.focus = focus;
        this.dailyAnswers = dailyAnswers;
        this.clock = clock;
    }

    /** Início. */
    @DarumaTransactional(readOnly = true)
    public HomeResponse home(PlayerRef ref, @Nullable String zoneHeader) {
        return HomeResponse.of(
                view(ref, zoneHeader),
                players.find(ref)
                        .map(player -> training.routineNamesOf(player.id()))
                        .orElse(Map.of()));
    }

    /** Ficha. */
    @DarumaTransactional(readOnly = true)
    public SheetResponse sheet(PlayerRef ref, @Nullable String zoneHeader) {
        return SheetResponse.of(view(ref, zoneHeader));
    }

    /** Semana: the week of {@code start} (the current one when absent). */
    @DarumaTransactional(readOnly = true)
    public WeekResponse week(PlayerRef ref, @Nullable String zoneHeader, @Nullable LocalDate start) {
        return week(ref, zoneHeader, start, clock.instant());
    }

    @DarumaTransactional(readOnly = true)
    public WeekResponse week(PlayerRef ref, @Nullable String zoneHeader, @Nullable LocalDate start, Instant now) {
        return WeekResponse.of(view(ref, zoneHeader, now), start);
    }

    /** The engine's state over every effective fact of the player, as of the game day in the request's zone. */
    @DarumaTransactional(readOnly = true)
    public CharacterView view(PlayerRef ref, @Nullable String zoneHeader) {
        return view(ref, zoneHeader, clock.instant());
    }

    @DarumaTransactional(readOnly = true)
    public CharacterView view(PlayerRef ref, @Nullable String zoneHeader, Instant now) {
        Optional<Player> player = players.find(ref);
        ZoneId zone = PlayerZones.resolve(zoneHeader, player.orElse(null));
        LocalDate today = new NightClock(now, zone).gameToday();
        LocalTime localTime = now.atZone(zone).toLocalTime();
        CharacterInput input =
                player.map(found -> load(found.id(), today, localTime)).orElseGet(() -> empty(today, localTime));
        Animal animal = player.flatMap(found -> profiles.profileOf(found.id()))
                .map(Profile::animal)
                .orElse(Animal.CAT);
        return new CharacterView(input, CharacterEngine.compute(input, Rules.CURRENT), animal, zone);
    }

    private CharacterInput load(long playerId, LocalDate today, LocalTime localTime) {
        Optional<Profile> profile = profiles.profileOf(playerId);
        List<StoredWorkout> stored = workouts.sessionsOf(playerId);
        AgendaInput agenda = agendas.inputOf(playerId).withSessions(routineMinutes(stored), sessionRoutines(stored));
        return new CharacterInput(
                today,
                profile.map(p -> new ProfileInput(p.birthDate(), p.sex())).orElse(null),
                profiles.settingsOf(playerId),
                sleep.nightsOf(playerId),
                legacyNights.legacyNightsOf(playerId),
                checkins.checkinsOf(playerId),
                checkins.answersOf(playerId),
                stored.stream().map(StoredWorkout::workout).toList(),
                readings.readingsOf(playerId),
                readings.booksOf(playerId),
                measurements.weightsOf(playerId),
                measurements.vo2maxOf(playerId),
                folgas.uses(playerId),
                plans(agenda, today),
                agenda,
                focus.events(playerId),
                localTime,
                dailyAnswers.effective(playerId, today.minusDays(1)));
    }

    /** The minutes of each routine's sessions, oldest first: what a workout block's length is read from. */
    private static Map<String, List<Integer>> routineMinutes(List<StoredWorkout> stored) {
        Map<String, List<Integer>> minutes = new HashMap<>();
        stored.stream()
                .filter(s -> s.routineCode() != null)
                .sorted(Comparator.comparing((StoredWorkout s) -> s.workout().day())
                        .thenComparing(s -> s.workout().firstRecorded()))
                .forEach(s -> minutes.computeIfAbsent(s.routineCode(), code -> new ArrayList<>())
                        .add(s.workout().minutes()));
        return minutes;
    }

    /** The routine of each session by day, in recording order; null for a session recorded without one. */
    private static Map<LocalDate, List<@Nullable String>> sessionRoutines(List<StoredWorkout> stored) {
        Map<LocalDate, List<@Nullable String>> routines = new HashMap<>();
        stored.stream()
                .sorted(Comparator.comparing((StoredWorkout s) -> s.workout().day())
                        .thenComparing(s -> s.workout().firstRecorded()))
                .forEach(s -> routines.computeIfAbsent(s.workout().day(), day -> new ArrayList<>())
                        .add(s.routineCode()));
        return routines;
    }

    /** The routines planned from the day before today through the last day of today's week: what the readers look at. */
    private static Map<LocalDate, List<String>> plans(AgendaInput agenda, LocalDate today) {
        LocalDate weekEnd = WeekEngine.weekStartOf(today, Rules.CURRENT).plusDays(6);
        return AgendaEngine.plans(agenda, today.minusDays(1), weekEnd);
    }

    private static CharacterInput empty(LocalDate today, LocalTime localTime) {
        return new CharacterInput(
                today,
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                Map.of(),
                AgendaInput.EMPTY,
                List.of(),
                localTime,
                List.of());
    }
}
