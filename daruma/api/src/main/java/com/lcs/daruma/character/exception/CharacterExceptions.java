package com.lcs.daruma.character.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** The refusals of spending a folga, of choosing a focus, of answering a daily question and of removing a record; the detail is the spec's text. */
public class CharacterExceptions {

    /** A folga the rules do not allow: no balance, outside the week's window, or a day that already counts. */
    public static class FolgaRefusedException extends DarumaException {
        public FolgaRefusedException(String slug, String message) {
            super(DarumaProblemType.ofSlug(slug), HttpStatus.UNPROCESSABLE_CONTENT, message);
        }
    }

    /** A new focus asked for while a current focus is still below Estável. */
    public static class FocusNotStableException extends DarumaException {
        public FocusNotStableException() {
            super(DarumaProblemType.FOCUS_NOT_STABLE, HttpStatus.CONFLICT, "Seu foco atual ainda não está Estável.");
        }
    }

    /** An answer to a daily question that is not open: already closed, never asked, or its point expired. */
    public static class QuestionNotOpenException extends DarumaException {
        public QuestionNotOpenException() {
            super(DarumaProblemType.QUESTION_NOT_OPEN, HttpStatus.CONFLICT, "Não há pergunta aberta para esse dia.");
        }
    }

    /** A removal that names a record the player does not have. */
    public static class RecordNotFoundException extends DarumaException {
        public RecordNotFoundException() {
            super(DarumaProblemType.NOT_FOUND, HttpStatus.NOT_FOUND, "Registro não encontrado.");
        }
    }
}
