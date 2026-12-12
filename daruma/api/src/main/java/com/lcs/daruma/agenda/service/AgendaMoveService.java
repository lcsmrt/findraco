package com.lcs.daruma.agenda.service;

import com.lcs.daruma.agenda.exception.AgendaExceptions;
import com.lcs.daruma.agenda.model.MoveCommand;
import com.lcs.daruma.agenda.repository.AgendaRepository;
import com.lcs.daruma.agenda.response.DayAgendaResponse;
import com.lcs.daruma.agenda.response.MovedResponse;
import com.lcs.daruma.character.model.AgendaBlock;
import com.lcs.daruma.character.model.AgendaEngine;
import com.lcs.daruma.character.model.AgendaInput;
import com.lcs.daruma.character.model.CharacterInput;
import com.lcs.daruma.character.model.EventInput;
import com.lcs.daruma.character.model.Rules;
import com.lcs.daruma.character.model.SeriesInput;
import com.lcs.daruma.character.model.SettingsHistory;
import com.lcs.daruma.character.service.CharacterService;
import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.night.service.PlayerService;
import com.lcs.daruma.shared.config.DarumaTransactional;
import com.lcs.daruma.shared.error.InvalidValueException;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * Moves a planned habit to another day of the week. The player's row stays locked while the engine judges the move on
 * the agenda as it is, so two moves of one block cannot both pass; a move only changes the block's day, never the
 * week's goals or folgas, which the engine derives from what was recorded.
 */
@Service
public class AgendaMoveService {

    private final PlayerService players;
    private final CharacterService characters;
    private final AgendaRepository agenda;
    private final Clock clock;

    public AgendaMoveService(PlayerService players, CharacterService characters, AgendaRepository agenda, Clock clock) {
        this.players = players;
        this.characters = characters;
        this.agenda = agenda;
        this.clock = clock;
    }

    @DarumaTransactional
    public MovedResponse move(PlayerRef ref, MoveCommand command) {
        return move(ref, command, clock.instant());
    }

    @DarumaTransactional
    public MovedResponse move(PlayerRef ref, MoveCommand command, Instant now) {
        Player player = players.lockForWrite(ref, null, now);
        CharacterInput input = characters.view(ref, player.zone().getId(), now).input();
        AgendaBlock block = find(input, command);
        if (!block.movable() || !block.movableDays().contains(command.toDay())) {
            throw new AgendaExceptions.MoveNotAllowedException();
        }
        if (block.eventId() != null) {
            if (agenda.moveEvent(player.id(), block.eventId(), block.version(), command.toDay()) == 0) {
                throw new AgendaExceptions.MoveNotAllowedException();
            }
        } else {
            agenda.insertOverride(
                    player.id(),
                    series(input.agenda(), block.seriesId()),
                    block.day(),
                    command.toDay(),
                    null,
                    null,
                    false);
        }
        CharacterInput moved = characters.view(ref, player.zone().getId(), now).input();
        SettingsHistory settings = new SettingsHistory(moved.settings(), Rules.CURRENT);
        return new MovedResponse(
                block.title(),
                block.kind().habit().map(h -> h.name().toLowerCase(Locale.ROOT)).orElse(null),
                block.day(),
                command.toDay(),
                DayAgendaResponse.of(AgendaEngine.dayOf(moved, settings, block.day())),
                DayAgendaResponse.of(AgendaEngine.dayOf(moved, settings, command.toDay())));
    }

    /** The block the command names, as the engine lays out its day; a stale version, or a series occurrence already moved away, is a refused move. */
    private static AgendaBlock find(CharacterInput input, MoveCommand command) {
        Long eventId = command.eventId();
        Long seriesId = command.seriesId();
        LocalDate day;
        if (eventId != null) {
            EventInput event = input.agenda().events().stream()
                    .filter(e -> e.id() == eventId && !e.cancelled())
                    .findFirst()
                    .orElseThrow(AgendaExceptions.EventNotFoundException::new);
            if (command.version() != null && command.version() != event.version()) {
                throw new AgendaExceptions.MoveNotAllowedException();
            }
            day = event.day();
        } else if (seriesId != null && command.day() != null) {
            series(input.agenda(), seriesId);
            day = command.day();
        } else {
            throw new InvalidValueException("eventId", "Informe eventId, ou seriesId com day.");
        }
        SettingsHistory settings = new SettingsHistory(input.settings(), Rules.CURRENT);
        return AgendaEngine.dayOf(input, settings, day).blocks().stream()
                .filter(b -> eventId != null
                        ? eventId.equals(b.eventId())
                        : b.eventId() == null && seriesId.equals(b.seriesId()))
                .findFirst()
                .orElseThrow(() -> eventId != null
                        ? new AgendaExceptions.EventNotFoundException()
                        : new AgendaExceptions.MoveNotAllowedException());
    }

    private static SeriesInput series(AgendaInput stored, Long seriesId) {
        return stored.series().stream()
                .filter(s -> s.id() == seriesId)
                .findFirst()
                .orElseThrow(AgendaExceptions.EventNotFoundException::new);
    }
}
