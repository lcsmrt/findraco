package com.lcs.daruma.score.service;

import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.NightFactService;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.response.CharacterResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/** Derives the character from the stored facts under the rules in force, on every read. */
@Service
public class ScoreService {

    private final PlayerService players;
    private final NightFactService facts;
    private final ScoreCalculator calculator;
    private final Clock clock;

    public ScoreService(PlayerService players, NightFactService facts, ScoreCalculator calculator, Clock clock) {
        this.players = players;
        this.facts = facts;
        this.calculator = calculator;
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
            return sheetOf(List.of(), zone, now, 1);
        }
        long id = player.get().id();
        return sheetOf(facts.factsOf(id), zone, now, player.get().maxLevel());
    }

    /** The character for given facts: the pure part, which a write also runs on facts it has not stored. */
    public CharacterSheet sheetOf(List<NightFact> factsOfPlayer, ZoneId zone, Instant now, int levelFloor) {
        return calculator.sheetOf(factsOfPlayer, zone, now, levelFloor);
    }
}
