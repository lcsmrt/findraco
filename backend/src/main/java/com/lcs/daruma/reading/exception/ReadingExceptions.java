package com.lcs.daruma.reading.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of recording a reading; the detail is the spec's text. */
public class ReadingExceptions {

    /** A reading of a book that was never registered (or that is someone else's). */
    public static class BookNotFoundException extends DarumaException {
        public BookNotFoundException() {
            super(DarumaProblemType.BOOK_NOT_FOUND, HttpStatus.UNPROCESSABLE_CONTENT, "Livro não cadastrado.");
        }
    }
}
