package com.lcs.daruma.agenda.service;

import com.lcs.daruma.agenda.repository.AgendaRepository;
import com.lcs.daruma.character.model.AgendaInput;
import com.lcs.daruma.shared.config.DarumaTransactional;
import java.time.LocalDate;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/** The agenda of a player: what the engine reads, and the training plan that Claude writes as training events. */
@Service
public class AgendaService {

    private final AgendaRepository agenda;

    public AgendaService(AgendaRepository agenda) {
        this.agenda = agenda;
    }

    /** Every series, event and habit time of the player. */
    @DarumaTransactional(readOnly = true)
    public AgendaInput inputOf(long playerId) {
        return new AgendaInput(
                agenda.seriesOf(playerId), agenda.eventsOf(playerId), agenda.habitTimesOf(playerId), Map.of());
    }

    /** Plans {@code routineCode} as the day's only training event, or clears the day's training when null. */
    @DarumaTransactional
    public void planTraining(long playerId, LocalDate day, @Nullable String routineCode) {
        agenda.deleteTrainingSingles(playerId, day);
        if (routineCode != null) {
            agenda.insertTrainingSingle(playerId, day, routineCode);
        }
    }
}
