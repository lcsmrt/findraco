package com.lcs.daruma.pause.service;

import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.model.PlayerZones;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.pause.exception.PauseExceptions;
import com.lcs.daruma.pause.model.Pause;
import com.lcs.daruma.pause.model.PauseRange;
import com.lcs.daruma.pause.repository.PauseRepository;
import com.lcs.daruma.pause.response.CancelPauseResponse;
import com.lcs.daruma.pause.response.PauseResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * The planned pauses of a player: nights off by design, which neither count toward the goal nor cost HP. A pause is
 * planned ahead (it starts tomorrow or later by the game's day), never overlaps another, and can be cancelled: before
 * it starts it disappears, once it started it ends on the current night.
 */
@Service
public class PauseService {

    private final PauseRepository pauses;
    private final PlayerService players;
    private final Clock clock;

    public PauseService(PauseRepository pauses, PlayerService players, Clock clock) {
        this.pauses = pauses;
        this.players = players;
        this.clock = clock;
    }

    @DarumaTransactional(readOnly = true)
    public List<PauseRange> rangesOf(long playerId) {
        return pauses.ranges(playerId);
    }

    @DarumaTransactional
    public PauseResponse plan(PlayerRef ref, LocalDate first, LocalDate last) {
        return plan(ref, first, last, clock.instant());
    }

    @DarumaTransactional
    public PauseResponse plan(PlayerRef ref, LocalDate first, LocalDate last, Instant now) {
        Player player = players.lockOrCreate(ref, PlayerZones.DEFAULT, now);
        // "Tomorrow" is the game's tomorrow: before 04:00 the game's day is still yesterday.
        if (!first.isAfter(new NightClock(now, player.zone()).gameToday())) {
            throw new PauseExceptions.PauseStartsTooEarlyException();
        }
        if (last.isBefore(first)) {
            throw new PauseExceptions.PauseEndsBeforeItStartsException();
        }
        if (pauses.overlaps(player.id(), first, last)) {
            throw new PauseExceptions.PauseOverlapsException();
        }
        return PauseResponse.from(pauses.insert(player.id(), first, last, now));
    }

    @DarumaTransactional
    public CancelPauseResponse cancel(PlayerRef ref, long pauseId) {
        return cancel(ref, pauseId, clock.instant());
    }

    @DarumaTransactional
    public CancelPauseResponse cancel(PlayerRef ref, long pauseId, Instant now) {
        Player player = players.lock(ref).orElseThrow(PauseExceptions.PauseNotFoundException::new);
        Pause pause = pauses.find(player.id(), pauseId).orElseThrow(PauseExceptions.PauseNotFoundException::new);
        LocalDate current = new NightClock(now, player.zone()).currentNight();
        if (pause.firstNight().isAfter(current)) {
            pauses.delete(pause.id());
            return new CancelPauseResponse(pause.id(), pause.firstNight(), pause.lastNight(), true);
        }
        // Started: it ends on the current night, which stays paused. One that already ended is left as it was.
        LocalDate end = pause.lastNight().isBefore(current) ? pause.lastNight() : current;
        pauses.endAt(pause.id(), end);
        return new CancelPauseResponse(pause.id(), pause.firstNight(), end, false);
    }

    @DarumaTransactional(readOnly = true)
    public List<PauseResponse> list(PlayerRef ref) {
        Optional<Player> player = players.find(ref);
        if (player.isEmpty()) {
            return List.of();
        }
        return pauses.list(player.get().id()).stream().map(PauseResponse::from).toList();
    }
}
