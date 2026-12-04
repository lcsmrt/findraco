package com.lcs.daruma.score.service;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.NightFactService;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.pause.service.PauseService;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.model.Rules;
import com.lcs.daruma.score.model.ScoreEngine;
import com.lcs.daruma.score.model.ScoreInput;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/** Derives the character from the stored facts under the rules in force, on every read. */
@Service
public class ScoreService {

    private final PlayerService players;
    private final NightFactService facts;
    private final PauseService pauses;
    private final Clock clock;

    public ScoreService(PlayerService players, NightFactService facts, PauseService pauses, Clock clock) {
        this.players = players;
        this.facts = facts;
        this.pauses = pauses;
        this.clock = clock;
    }

    /**
     * The character of a player. A player nobody wrote for yet has no row and gets the empty character; nothing is
     * written.
     */
    @DarumaTransactional(readOnly = true)
    public CharacterResponse character(PlayerRef ref, @Nullable String zoneHeader) {
        return CharacterResponse.from(sheet(ref, zoneHeader, clock.instant()));
    }

    @DarumaTransactional(readOnly = true)
    public CharacterSheet sheet(PlayerRef ref, @Nullable String zoneHeader, Instant now) {
        Optional<Player> player = players.find(ref);
        ZoneId zone = PlayerZones.resolve(zoneHeader, player.orElse(null));
        if (player.isEmpty()) {
            return sheetOf(List.of(), List.of(), zone, now, 1);
        }
        long id = player.get().id();
        return sheetOf(
                facts.factsOf(id), pauses.rangesOf(id), zone, now, player.get().maxLevel());
    }

    /** The character for given facts and pauses: the pure part, which a write also runs on facts it has not stored. */
    public CharacterSheet sheetOf(
            List<NightFact> factsOfPlayer, List<PauseRange> pausesOfPlayer, ZoneId zone, Instant now, int levelFloor) {
        NightClock clock = new NightClock(now, zone);
        ScoreInput input = new ScoreInput(
                factsOfPlayer, pausesOfPlayer, clock.currentNight(), clock.gameToday(), now.atZone(zone), levelFloor);
        return new CharacterSheet(
                ScoreEngine.score(input, Rules.CURRENT),
                Rules.CURRENT.version(),
                clock.currentNight(),
                effectiveResult(factsOfPlayer, clock.currentNight()));
    }

    private static @Nullable NightResult effectiveResult(List<NightFact> factsOfPlayer, LocalDate night) {
        return factsOfPlayer.stream()
                .filter(fact -> fact.night().equals(night))
                .max(Comparator.comparing(NightFact::recordedAt).thenComparingLong(NightFact::id))
                .map(NightFact::result)
                .filter(result -> result != NightResult.REMOVIDA)
                .orElse(null);
    }
}
