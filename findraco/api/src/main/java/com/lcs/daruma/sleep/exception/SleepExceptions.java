package com.lcs.daruma.sleep.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of recording a night; their details are the user-facing Portuguese texts of the spec. */
public class SleepExceptions {

    /** The wake time is after now: the night has not ended. */
    public static class NightNotFinishedException extends DarumaException {
        public NightNotFinishedException() {
            super(
                    DarumaProblemType.NIGHT_NOT_FINISHED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Essa noite ainda não terminou.");
        }
    }

    /** A night shorter than 30 minutes or longer than 16 hours is a typo, not a night. */
    public static class InvalidSleepTimesException extends DarumaException {
        public InvalidSleepTimesException() {
            super(
                    DarumaProblemType.INVALID_SLEEP_TIMES,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "Horários inválidos: a noite precisa durar entre 30 min e 16 h.");
        }
    }
}
