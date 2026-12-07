package com.lcs.daruma.shared.error;

import org.springframework.http.HttpStatus;

/** A value outside what the rules accept, answered as a 422 that names the field; the detail is the user's message. */
public class InvalidValueException extends DarumaException {

    public InvalidValueException(String field, String detail) {
        super(DarumaProblemType.VALIDATION_FAILED, HttpStatus.UNPROCESSABLE_CONTENT, field, detail);
    }
}
