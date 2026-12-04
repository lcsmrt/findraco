package com.lcs.daruma.pause.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of planning and cancelling a pause, worded in Portuguese for the player. */
public class PauseExceptions {

    public static class PauseStartsTooEarlyException extends DarumaException {
        public PauseStartsTooEarlyException() {
            super(
                    DarumaProblemType.PAUSE_STARTS_TOO_EARLY,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "inicio",
                    "Pausa precisa começar a partir de amanhã.");
        }
    }

    public static class PauseEndsBeforeItStartsException extends DarumaException {
        public PauseEndsBeforeItStartsException() {
            super(
                    DarumaProblemType.PAUSE_RANGE_INVALID,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "fim",
                    "A pausa não pode terminar antes de começar.");
        }
    }

    public static class PauseOverlapsException extends DarumaException {
        public PauseOverlapsException() {
            super(
                    DarumaProblemType.PAUSE_OVERLAPS,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Já existe uma pausa nesses dias.");
        }
    }

    public static class PauseNotFoundException extends DarumaException {
        public PauseNotFoundException() {
            super(DarumaProblemType.PAUSE_NOT_FOUND, HttpStatus.NOT_FOUND, "Pausa não encontrada.");
        }
    }
}
