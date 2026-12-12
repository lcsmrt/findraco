package com.lcs.daruma.profile.service;

import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.character.model.SettingsInput;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.Profile;
import com.lcs.daruma.profile.model.Sex;
import com.lcs.daruma.profile.model.TargetsCommand;
import com.lcs.daruma.profile.repository.ProfileRepository;
import com.lcs.daruma.profile.response.ProfileResponse;
import com.lcs.daruma.profile.response.TargetsResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * The profile and the targets. Targets are rows by the day they take effect, so changing one never rewrites a past
 * week; a change copies what it does not name from the row in force on that day.
 */
@Service
public class ProfileService {

    private static final int MAX_PER_WEEK = 7;

    private final PlayerService players;
    private final ProfileRepository profiles;
    private final Clock clock;

    public ProfileService(PlayerService players, ProfileRepository profiles, Clock clock) {
        this.players = players;
        this.profiles = profiles;
        this.clock = clock;
    }

    /** The profile of a player; empty until something configured it. */
    @DarumaTransactional(readOnly = true)
    public Optional<Profile> profileOf(long playerId) {
        return profiles.profile(playerId);
    }

    /** The targets history of a player, oldest first; empty means the defaults apply. */
    @DarumaTransactional(readOnly = true)
    public List<SettingsInput> settingsOf(long playerId) {
        return profiles.settings(playerId);
    }

    /** Sets what is named of the birth date, the sex and the companion; the rest stays. */
    @DarumaTransactional
    public ProfileResponse configure(
            PlayerRef ref,
            @Nullable LocalDate birthDate,
            @Nullable Sex sex,
            @Nullable Animal animal,
            @Nullable ZoneId zone,
            Instant now) {
        Player player = players.lockForWrite(ref, zone, now);
        if (birthDate != null && birthDate.isAfter(new NightClock(now, player.zone()).gameToday())) {
            throw new InvalidValueException("nascimento", "Data de nascimento no futuro.");
        }
        profiles.upsert(player.id(), birthDate, sex, animal, now);
        return ProfileResponse.of(profiles.profile(player.id()).orElseThrow());
    }

    @DarumaTransactional
    public ProfileResponse setCompanion(PlayerRef ref, Animal animal, @Nullable ZoneId zone) {
        return configure(ref, null, null, animal, zone, clock.instant());
    }

    /** Stores a new targets row from the given day (default: this week's first day), copying what is not named. */
    @DarumaTransactional
    public TargetsResponse setTargets(PlayerRef ref, TargetsCommand command, @Nullable ZoneId zone, Instant now) {
        Player player = players.lockForWrite(ref, zone, now);
        requirePerWeek("treinos_semana", command.trainingPerWeek());
        requirePerWeek("dias_leitura_semana", command.readingDaysPerWeek());
        LocalDate from = command.effectiveFrom() != null
                ? command.effectiveFrom()
                : NightClock.weekOf(new NightClock(now, player.zone()).gameToday());
        SettingsInput inForce = new SettingsHistory(profiles.settings(player.id()), Rules.CURRENT).inForce(from);
        Map<DayOfWeek, LocalTime> wake = new EnumMap<>(DayOfWeek.class);
        wake.putAll(inForce.wake());
        command.wake().forEach((day, time) -> {
            if (time == null) {
                wake.remove(day);
            } else {
                wake.put(day, time);
            }
        });
        SettingsInput row = new SettingsInput(
                from,
                now,
                command.trainingPerWeek() != null ? command.trainingPerWeek() : inForce.trainingPerWeek(),
                command.readingDaysPerWeek() != null ? command.readingDaysPerWeek() : inForce.readingDaysPerWeek(),
                wake);
        profiles.insertSettings(player.id(), row);
        return TargetsResponse.of(row);
    }

    private static void requirePerWeek(String field, @Nullable Integer value) {
        if (value != null && (value < 1 || value > MAX_PER_WEEK)) {
            throw new InvalidValueException(field, "Use de 1 a " + MAX_PER_WEEK + " por semana.");
        }
    }
}
