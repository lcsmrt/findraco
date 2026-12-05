package com.lcs.daruma.night.service;

import com.lcs.daruma.night.exception.NightExceptions;
import com.lcs.daruma.night.model.NewNightFact;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.model.RecordNightCommand;
import com.lcs.daruma.night.model.StoredNightFact;
import com.lcs.daruma.night.repository.NightFactRepository;
import com.lcs.daruma.night.response.RecordNightResponse;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.pause.service.PauseService;
import com.lcs.daruma.score.model.CharacterSheet;
import com.lcs.daruma.score.model.Rules;
import com.lcs.daruma.score.service.ScoreService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Records a night: resolves which night it is, refuses what the rules refuse, stores one immutable fact and answers
 * what it earned. The rules need the clock, the other facts and the pauses, so they live here and not in the
 * entities; the player's row is locked for the whole write, so two concurrent writes cannot both pass the folga
 * check.
 */
@Service
public class NightService {

    /** The version of the stored shape of a fact. */
    static final int SCHEMA_VERSION = 1;

    private final PlayerService players;
    private final NightFactRepository facts;
    private final PauseService pauses;
    private final ScoreService scores;
    private final Clock clock;

    public NightService(
            PlayerService players, NightFactRepository facts, PauseService pauses, ScoreService scores, Clock clock) {
        this.players = players;
        this.facts = facts;
        this.pauses = pauses;
        this.scores = scores;
        this.clock = clock;
    }

    @DarumaTransactional
    public RecordNightResponse record(PlayerRef ref, RecordNightCommand command) {
        return record(ref, command, clock.instant());
    }

    @DarumaTransactional
    public RecordNightResponse record(PlayerRef ref, RecordNightCommand command, Instant now) {
        if (command.result() == NightResult.REMOVIDA) {
            throw new NightExceptions.ResultNotRecordableException();
        }
        ZoneId requested = command.zone();
        Player player = players.lockOrCreate(ref, requested != null ? requested : PlayerZones.DEFAULT, now);
        ZoneId zone = requested != null ? requested : player.zone();
        List<PauseRange> pauseRanges = pauses.rangesOf(player.id());

        if (command.idempotencyKey() != null) {
            Optional<StoredNightFact> stored = facts.findByKey(player.id(), command.idempotencyKey());
            if (stored.isPresent()) {
                return replay(player, stored.get(), pauseRanges, zone, now);
            }
        }

        NightClock requestClock = new NightClock(now, zone);
        LocalDate night = command.night() != null ? command.night() : requestClock.currentNight();
        // A night already judged keeps the zone of its fact: moving to another zone does not reopen or close it.
        NightClock judging = facts.effective(player.id(), night)
                .map(existing -> new NightClock(now, existing.zone()))
                .orElse(requestClock);
        refuseWhatTheRulesRefuse(player, command.result(), night, judging, pauseRanges);

        List<NightFact> before = facts.facts(player.id());
        CharacterSheet beforeSheet = scores.sheetOf(before, pauseRanges, zone, now, player.maxLevel());
        long id = facts.insert(new NewNightFact(
                player.id(),
                night,
                command.result(),
                now,
                zone,
                SCHEMA_VERSION,
                Rules.CURRENT.version(),
                command.source(),
                command.idempotencyKey()));
        List<NightFact> after = new ArrayList<>(before);
        after.add(new NightFact(id, night, command.result(), now));
        CharacterSheet afterSheet = scores.sheetOf(after, pauseRanges, zone, now, player.maxLevel());

        players.raiseMaxLevel(
                player.id(),
                Math.max(beforeSheet.score().level(), afterSheet.score().level()));
        if (requested != null && !requested.equals(player.zone())) {
            players.updateZone(player.id(), requested);
        }
        return RecordNightResponse.from(
                night,
                command.result(),
                afterSheet.score().xp() - beforeSheet.score().xp(),
                afterSheet);
    }

    /**
     * Withdraws a folga by recording a superseding fact {@code removida} (facts are never changed), while the folga is
     * the night's effective fact and its 23:30, in the zone it was marked in, has not passed. A night without a folga
     * and a folga past its 23:30 are refused with their own messages.
     */
    @DarumaTransactional
    public RecordNightResponse removeFolga(PlayerRef ref, LocalDate night, NightSource source, Instant now) {
        Player player = players.lock(ref).orElseThrow(NightExceptions.NoFolgaToRemoveException::new);
        StoredNightFact folga = facts.effective(player.id(), night)
                .filter(stored -> stored.fact().result() == NightResult.FOLGA)
                .orElseThrow(NightExceptions.NoFolgaToRemoveException::new);
        if (!new NightClock(now, folga.zone()).folgaOpen(night)) {
            throw new NightExceptions.FolgaNotRemovableException();
        }

        List<PauseRange> pauseRanges = pauses.rangesOf(player.id());
        List<NightFact> before = facts.facts(player.id());
        CharacterSheet beforeSheet = scores.sheetOf(before, pauseRanges, folga.zone(), now, player.maxLevel());
        long id = facts.insert(new NewNightFact(
                player.id(),
                night,
                NightResult.REMOVIDA,
                now,
                folga.zone(),
                SCHEMA_VERSION,
                Rules.CURRENT.version(),
                source,
                null));
        List<NightFact> after = new ArrayList<>(before);
        after.add(new NightFact(id, night, NightResult.REMOVIDA, now));
        CharacterSheet afterSheet = scores.sheetOf(after, pauseRanges, folga.zone(), now, player.maxLevel());
        players.raiseMaxLevel(
                player.id(),
                Math.max(beforeSheet.score().level(), afterSheet.score().level()));
        return RecordNightResponse.from(
                night,
                NightResult.REMOVIDA,
                afterSheet.score().xp() - beforeSheet.score().xp(),
                afterSheet);
    }

    private void refuseWhatTheRulesRefuse(
            Player player, NightResult result, LocalDate night, NightClock judging, List<PauseRange> pauseRanges) {
        if (pauseRanges.stream().anyMatch(pause -> pause.contains(night))) {
            throw new NightExceptions.NightPausedException();
        }
        if (result == NightResult.FOLGA) {
            if (!judging.folgaOpen(night)) {
                throw new NightExceptions.FolgaTooLateException();
            }
            // Re-marking the same night is a correction, not a second folga: it is left out of the count.
            boolean anotherFolgaInTheWeek = facts.effectiveInWeek(player.id(), NightClock.weekOf(night)).stream()
                    .filter(stored -> !stored.fact().night().equals(night))
                    .anyMatch(stored -> stored.fact().result() == NightResult.FOLGA);
            if (anotherFolgaInTheWeek) {
                throw new NightExceptions.FolgaAlreadyUsedException();
            }
            return;
        }
        if (!judging.hasStarted(night)) {
            throw new NightExceptions.NightNotStartedException();
        }
        if (judging.weekClosed(night)) {
            throw new NightExceptions.RecordWindowClosedException();
        }
    }

    /** A retry: the stored fact and the current character, the XP it earned worked out from the facts around it. */
    private RecordNightResponse replay(
            Player player, StoredNightFact stored, List<PauseRange> pauseRanges, ZoneId zone, Instant now) {
        List<NightFact> all = facts.facts(player.id());
        long id = stored.fact().id();
        int xpWith = scores.sheetOf(
                        all.stream().filter(fact -> fact.id() <= id).toList(),
                        pauseRanges,
                        zone,
                        now,
                        player.maxLevel())
                .score()
                .xp();
        int xpWithout = scores.sheetOf(
                        all.stream().filter(fact -> fact.id() < id).toList(), pauseRanges, zone, now, player.maxLevel())
                .score()
                .xp();
        return RecordNightResponse.from(
                stored.fact().night(),
                stored.fact().result(),
                xpWith - xpWithout,
                scores.sheetOf(all, pauseRanges, zone, now, player.maxLevel()));
    }
}
