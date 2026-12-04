package com.lcs.daruma.night.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/**
 * The refusals of recording a night. Their details are the user-facing Portuguese texts of the spec: the PWA shows
 * them and Claude reads them as the tool's error.
 */
public class NightExceptions {

    public static class NightNotStartedException extends DarumaException {
        public NightNotStartedException() {
            super(
                    DarumaProblemType.NIGHT_NOT_STARTED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Essa noite ainda não começou.");
        }
    }

    public static class NightPausedException extends DarumaException {
        public NightPausedException() {
            super(DarumaProblemType.NIGHT_PAUSED, HttpStatus.UNPROCESSABLE_CONTENT, "Essa noite está em pausa.");
        }
    }

    public static class RecordWindowClosedException extends DarumaException {
        public RecordWindowClosedException() {
            super(
                    DarumaProblemType.RECORD_WINDOW_CLOSED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "O prazo dessa noite acabou.");
        }
    }

    public static class FolgaTooLateException extends DarumaException {
        public FolgaTooLateException() {
            super(
                    DarumaProblemType.FOLGA_TOO_LATE,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Folga só vale marcada até 23h30 da própria noite.");
        }
    }

    public static class FolgaAlreadyUsedException extends DarumaException {
        public FolgaAlreadyUsedException() {
            super(
                    DarumaProblemType.FOLGA_ALREADY_USED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Já existe uma folga nesta semana.");
        }
    }

    /** {@code removida} is how the engine reads a withdrawn folga; it is written only by removing one. */
    public static class ResultNotRecordableException extends DarumaException {
        public ResultNotRecordableException() {
            super(
                    DarumaProblemType.RESULT_NOT_RECORDABLE,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "result",
                    "A night is recorded as FIZ, FALHEI or FOLGA.");
        }
    }

    /** Removing a folga is open until 23:30 of its night. */
    public static class FolgaNotRemovableException extends DarumaException {
        public FolgaNotRemovableException() {
            super(
                    DarumaProblemType.FOLGA_NOT_REMOVABLE,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Folga só pode ser desmarcada até 23h30 da própria noite.");
        }
    }

    /** Only a night whose effective fact is a folga has one to remove. */
    public static class NoFolgaToRemoveException extends DarumaException {
        public NoFolgaToRemoveException() {
            super(
                    DarumaProblemType.NO_FOLGA_TO_REMOVE,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Essa noite não tem folga marcada.");
        }
    }
}
