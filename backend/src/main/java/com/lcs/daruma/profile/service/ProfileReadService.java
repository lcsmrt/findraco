package com.lcs.daruma.profile.service;

import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.profile.model.Animal;
import com.lcs.daruma.profile.model.Profile;
import com.lcs.daruma.profile.response.ProfileDetailResponse;
import com.lcs.daruma.profile.response.TargetsInForceResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * What the profile screen shows: the profile, the targets in force on the game's today and the latest weight and
 * VO2max. A read never writes, and a player nobody wrote for yet gets the defaults.
 */
@Service
public class ProfileReadService {

    private final PlayerService players;
    private final ProfileService profiles;
    private final MeasurementService measurements;
    private final Clock clock;

    public ProfileReadService(
            PlayerService players, ProfileService profiles, MeasurementService measurements, Clock clock) {
        this.players = players;
        this.profiles = profiles;
        this.measurements = measurements;
        this.clock = clock;
    }

    @DarumaTransactional(readOnly = true)
    public ProfileDetailResponse profile(PlayerRef ref, @Nullable String zoneHeader) {
        Optional<Player> player = players.find(ref);
        ZoneId zone = PlayerZones.resolve(zoneHeader, player.orElse(null));
        LocalDate today = new NightClock(clock.instant(), zone).gameToday();
        long playerId = player.map(Player::id).orElse(-1L);
        Optional<Profile> profile = profiles.profileOf(playerId);
        TargetsInForceResponse targets = TargetsInForceResponse.of(
                new SettingsHistory(profiles.settingsOf(playerId), Rules.CURRENT).inForce(today));
        return new ProfileDetailResponse(
                profile.map(Profile::birthDate).orElse(null),
                profile.map(Profile::sex).orElse(null),
                profile.map(Profile::animal).orElse(Animal.CAT).column(),
                targets,
                measurements.latestWeight(playerId).orElse(null),
                measurements.latestVo2max(playerId).orElse(null));
    }
}
