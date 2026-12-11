package com.lcs.daruma.character.service;

import com.lcs.daruma.character.exception.CharacterExceptions;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.repository.FocusRepository;
import com.lcs.daruma.character.response.FociResponse;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * Chooses and releases the focus habits. The player's row stays locked while the engine judges the choice on the facts
 * as they are, so two choices at once cannot both pass the "every focus is Estável" rule; a choice that changes
 * nothing stores nothing.
 */
@Service
public class FocusService {

    private final PlayerService players;
    private final CharacterService characters;
    private final FocusRepository focus;
    private final Clock clock;

    public FocusService(PlayerService players, CharacterService characters, FocusRepository focus, Clock clock) {
        this.players = players;
        this.characters = characters;
        this.focus = focus;
        this.clock = clock;
    }

    @DarumaTransactional
    public FociResponse add(PlayerRef ref, Habit habit, NightSource source) {
        return add(ref, habit, source, clock.instant());
    }

    @DarumaTransactional
    public FociResponse add(PlayerRef ref, Habit habit, NightSource source, Instant now) {
        Player player = players.lockForWrite(ref, null, now);
        CharacterView view = characters.view(ref, player.zone().getId(), now);
        if (view.state().foci().contains(habit)) {
            return FociResponse.of(view.state().foci());
        }
        if (!view.state().canAddFocus()) {
            throw new CharacterExceptions.FocusNotStableException();
        }
        store(player, habit, true, source, now);
        return answer(ref, player, now);
    }

    @DarumaTransactional
    public FociResponse remove(PlayerRef ref, Habit habit, NightSource source) {
        return remove(ref, habit, source, clock.instant());
    }

    @DarumaTransactional
    public FociResponse remove(PlayerRef ref, Habit habit, NightSource source, Instant now) {
        Player player = players.lockForWrite(ref, null, now);
        CharacterView view = characters.view(ref, player.zone().getId(), now);
        if (!view.state().foci().contains(habit)) {
            return FociResponse.of(view.state().foci());
        }
        store(player, habit, false, source, now);
        return answer(ref, player, now);
    }

    private void store(Player player, Habit habit, boolean add, NightSource source, Instant now) {
        focus.insert(
                FactStamp.of(
                        player.id(),
                        "focus:" + habit.name().toLowerCase(Locale.ROOT) + ":" + now.toEpochMilli(),
                        now,
                        player.zone(),
                        source,
                        null),
                habit,
                add);
    }

    private FociResponse answer(PlayerRef ref, Player player, Instant now) {
        return FociResponse.of(
                characters.view(ref, player.zone().getId(), now).state().foci());
    }
}
