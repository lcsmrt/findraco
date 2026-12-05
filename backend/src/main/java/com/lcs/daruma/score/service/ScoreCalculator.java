package com.lcs.daruma.score.service;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.model.Rules;
import com.lcs.daruma.score.model.ScoreEngine;
import com.lcs.daruma.score.model.ScoreInput;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * The pure part of the character: facts and pauses in, sheet out, with no reads of its own. It stands apart from
 * {@link ScoreService} so that a write in another feature (a pause) can settle the level floor without a cycle.
 */
@Service
public class ScoreCalculator {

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
