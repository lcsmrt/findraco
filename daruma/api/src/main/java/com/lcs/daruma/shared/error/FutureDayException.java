package com.lcs.daruma.shared.error;

import org.springframework.http.HttpStatus;

/** Only the future is refused (U5): a record can be made for any day up to the game's today. */
public class FutureDayException extends DarumaException {

    public FutureDayException() {
        super(DarumaProblemType.FUTURE_DAY, HttpStatus.UNPROCESSABLE_CONTENT, "Esse dia ainda não chegou.");
    }
}
