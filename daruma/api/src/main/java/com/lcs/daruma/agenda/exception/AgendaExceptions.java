package com.lcs.daruma.agenda.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of moving an agenda block, of naming an activity the player does not have and of editing sleep as an event; the detail is the spec's text. */
public class AgendaExceptions {

    /** A move the rules do not allow: a past or done block, a day outside today through Saturday, or a block that changed since it was read. */
    public static class MoveNotAllowedException extends DarumaException {
        public MoveNotAllowedException() {
            super(
                    DarumaProblemType.MOVE_NOT_ALLOWED,
                    HttpStatus.CONFLICT,
                    "Esse bloco não pode ser movido para esse dia.");
        }
    }

    /** An activity that is not on the player's agenda (never stored, removed, or no longer on that day). */
    public static class EventNotFoundException extends DarumaException {
        public EventNotFoundException() {
            super(DarumaProblemType.EVENT_NOT_FOUND, HttpStatus.NOT_FOUND, "Atividade não encontrada.");
        }
    }

    /** Sleep is changed through its own tools: the series cannot be removed or edited as an event, only a night removed. */
    public static class SleepSeriesRequiredException extends DarumaException {
        public SleepSeriesRequiredException() {
            super(
                    DarumaProblemType.SLEEP_SERIES_REQUIRED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "O sono não se remove nem se edita como evento: use horario_sono para mudar o horário e "
                            + "remover_sono para tirar uma noite.");
        }
    }
}
