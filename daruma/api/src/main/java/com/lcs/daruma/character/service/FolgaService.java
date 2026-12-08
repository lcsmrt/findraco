package com.lcs.daruma.character.service;

import com.lcs.daruma.character.exception.CharacterExceptions;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.FolgaRefusal;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.repository.FolgaUseRepository;
import com.lcs.daruma.character.response.FolgaUsedResponse;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * Spends a folga: counts a day toward one habit's weekly goal. The player's row stays locked while the engine judges
 * the use on the facts as they are, so two folgas cannot spend the same balance; a refused use stores nothing.
 */
@Service
public class FolgaService {

    private final PlayerService players;
    private final CharacterService characters;
    private final FolgaUseRepository folgas;
    private final Clock clock;

    public FolgaService(PlayerService players, CharacterService characters, FolgaUseRepository folgas, Clock clock) {
        this.players = players;
        this.characters = characters;
        this.folgas = folgas;
        this.clock = clock;
    }

    @DarumaTransactional
    public FolgaUsedResponse use(PlayerRef ref, Habit habit, LocalDate day) {
        return use(ref, habit, day, clock.instant());
    }

    @DarumaTransactional
    public FolgaUsedResponse use(PlayerRef ref, Habit habit, LocalDate day, Instant now) {
        Player player = players.lockForWrite(ref, null, now);
        CharacterView view = characters.view(ref, player.zone().getId(), now);
        FolgaRefusal refusal = view.state().weeks().folgaRefusal(habit, day).orElse(null);
        if (refusal != null) {
            throw new CharacterExceptions.FolgaRefusedException(refusal.slug(), refusal.message());
        }
        folgas.insert(
                FactStamp.of(
                        player.id(),
                        habit.name().toLowerCase(Locale.ROOT) + ":" + day,
                        now,
                        player.zone(),
                        NightSource.MCP,
                        null),
                habit,
                day);
        return new FolgaUsedResponse(
                habit.name().toLowerCase(Locale.ROOT),
                habit.label(),
                day,
                view.state().weeks().balance(habit) - 1);
    }
}
