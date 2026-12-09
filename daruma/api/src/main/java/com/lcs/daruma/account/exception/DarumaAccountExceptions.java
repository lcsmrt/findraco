package com.lcs.daruma.account.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

public class DarumaAccountExceptions {

    /** Erasing is destructive and the PWA asks the player to type the word; any other text deletes nothing. */
    public static class DeleteNotConfirmedException extends DarumaException {
        public DeleteNotConfirmedException() {
            super(
                    DarumaProblemType.DELETE_NOT_CONFIRMED,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "confirmation",
                    "Type APAGAR to delete every Daruma record.");
        }
    }
}
