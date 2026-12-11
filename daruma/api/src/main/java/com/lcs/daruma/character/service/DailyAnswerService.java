package com.lcs.daruma.character.service;

import com.lcs.daruma.character.exception.CharacterExceptions;
import com.lcs.daruma.character.model.CharacterView;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.repository.DailyAnswerRepository;
import com.lcs.daruma.character.response.DailyAnswerResponse;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Closes a daily question with a negative answer. The player's row stays locked while the engine says whether the
 * question is open, so a double tap or Claude answering after the panel finds it closed and is refused.
 */
@Service
public class DailyAnswerService {

    private final PlayerService players;
    private final CharacterService characters;
    private final DailyAnswerRepository answers;
    private final Clock clock;

    public DailyAnswerService(
            PlayerService players, CharacterService characters, DailyAnswerRepository answers, Clock clock) {
        this.players = players;
        this.characters = characters;
        this.answers = answers;
        this.clock = clock;
    }

    @DarumaTransactional
    public DailyAnswerResponse answer(
            PlayerRef ref, Habit habit, LocalDate day, @Nullable String idempotencyKey, NightSource source) {
        return answer(ref, habit, day, idempotencyKey, source, null);
    }

    /** {@code zone} is the request's zone: the one that decides what is open, as on Início. */
    @DarumaTransactional
    public DailyAnswerResponse answer(
            PlayerRef ref,
            Habit habit,
            LocalDate day,
            @Nullable String idempotencyKey,
            NightSource source,
            @Nullable ZoneId zone) {
        return answer(ref, habit, day, idempotencyKey, source, zone, clock.instant());
    }

    @DarumaTransactional
    public DailyAnswerResponse answer(
            PlayerRef ref,
            Habit habit,
            LocalDate day,
            @Nullable String idempotencyKey,
            NightSource source,
            @Nullable ZoneId zone,
            Instant now) {
        Player player = players.lockForWrite(ref, zone, now);
        if (idempotencyKey != null) {
            Optional<DailyAnswerResponse> stored = answers.findByKey(player.id(), idempotencyKey);
            if (stored.isPresent()) {
                return stored.get();
            }
        }
        CharacterView view = characters.view(ref, player.zone().getId(), now);
        boolean open = view.state().questions().stream()
                .anyMatch(
                        question -> question.habit() == habit && question.day().equals(day));
        if (!open) {
            throw new CharacterExceptions.QuestionNotOpenException();
        }
        answers.insert(
                FactStamp.of(
                        player.id(),
                        habit.name().toLowerCase(Locale.ROOT) + ":" + day,
                        now,
                        player.zone(),
                        source,
                        idempotencyKey),
                habit,
                day);
        return new DailyAnswerResponse(habit.name().toLowerCase(Locale.ROOT), day);
    }
}
