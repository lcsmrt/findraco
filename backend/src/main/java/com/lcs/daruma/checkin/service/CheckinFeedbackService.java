package com.lcs.daruma.checkin.service;

import com.lcs.daruma.character.model.Status;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.checkin.model.RecordCheckinCommand;
import com.lcs.daruma.checkin.response.CheckinResponse;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.OptionalDouble;
import org.springframework.stereotype.Service;

/**
 * Records a check-in and answers with the Fadiga and Estresse it leaves, whether or not Início shows them. It sits
 * beside {@link CheckinService}, which {@link CharacterService} depends on, so the write service cannot read the
 * character itself.
 */
@Service
public class CheckinFeedbackService {

    private final CheckinService checkins;
    private final CharacterService character;
    private final Clock clock;

    public CheckinFeedbackService(CheckinService checkins, CharacterService character, Clock clock) {
        this.checkins = checkins;
        this.character = character;
        this.clock = clock;
    }

    @DarumaTransactional
    public CheckinResponse recordCheckin(PlayerRef ref, RecordCheckinCommand command) {
        return recordCheckin(ref, command, clock.instant());
    }

    @DarumaTransactional
    public CheckinResponse recordCheckin(PlayerRef ref, RecordCheckinCommand command, Instant now) {
        CheckinResponse answer = checkins.record(ref, command, now);
        ZoneId zone = command.zone();
        Status status = character
                .view(ref, zone == null ? null : zone.getId(), now)
                .state()
                .status();
        OptionalDouble estresse = status.estresse();
        return answer.withStatus(
                (int) Math.round(status.fadiga()),
                estresse.isPresent() ? (int) Math.round(estresse.getAsDouble()) : null);
    }
}
