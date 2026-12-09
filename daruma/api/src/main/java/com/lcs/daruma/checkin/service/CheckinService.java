package com.lcs.daruma.checkin.service;

import com.lcs.daruma.character.model.AnswerInput;
import com.lcs.daruma.character.model.CheckinInput;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.model.StillAnswer;
import com.lcs.daruma.checkin.repository.CheckinRepository;
import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightClock;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.FutureDayException;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Stores the morning check-in for a game day, a later one for the same day superseding it, and the answers to the
 * "still?" questions. Energia never reads it; Fadiga, Estresse and the conditions do.
 */
@Service
public class CheckinService {

    private final PlayerService players;
    private final CheckinRepository checkins;
    private final Clock clock;

    public CheckinService(PlayerService players, CheckinRepository checkins, Clock clock) {
        this.players = players;
        this.checkins = checkins;
        this.clock = clock;
    }

    @DarumaTransactional
    public CheckinResponse record(PlayerRef ref, RecordCheckinCommand command) {
        return record(ref, command, clock.instant());
    }

    @DarumaTransactional
    public CheckinResponse record(PlayerRef ref, RecordCheckinCommand command, Instant now) {
        command.answers().forEach(CheckinService::requireBodyCondition);
        Player player = players.lockForWrite(ref, command.zone(), now);
        if (command.idempotencyKey() != null) {
            Optional<CheckinInput> stored = checkins.findByKey(player.id(), command.idempotencyKey());
            if (stored.isPresent()) {
                return CheckinResponse.of(stored.get());
            }
        }
        LocalDate today = new NightClock(now, player.zone()).gameToday();
        LocalDate day = command.day() != null ? command.day() : today;
        if (day.isAfter(today)) {
            throw new FutureDayException();
        }
        CheckinInput checkin =
                new CheckinInput(day, command.sleepQuality(), command.stress(), command.fatigue(), command.soreness());
        checkins.insert(
                FactStamp.of(
                        player.id(), day.toString(), now, player.zone(), command.source(), command.idempotencyKey()),
                checkin);
        command.answers().forEach(answer -> checkins.insertAnswer(player.id(), day, answer, now, player.zone()));
        return CheckinResponse.of(checkin);
    }

    /** The effective check-in of each day, oldest first: what the engine reads. */
    @DarumaTransactional(readOnly = true)
    public List<CheckinInput> checkinsOf(long playerId) {
        return checkins.effective(playerId);
    }

    @DarumaTransactional(readOnly = true)
    public List<AnswerInput> answersOf(long playerId) {
        return checkins.answers(playerId);
    }

    /** Only a condition that comes from the body is asked about (U13), and soreness needs its muscle group. */
    private static void requireBodyCondition(StillAnswer answer) {
        if (answer.condition() != ConditionCode.DOR_MUSCULAR || answer.muscleGroup() == null) {
            throw new InvalidValueException(
                    "answers", "Só a dor muscular tem a pergunta 'ainda?', e ela precisa do grupo muscular.");
        }
    }
}
