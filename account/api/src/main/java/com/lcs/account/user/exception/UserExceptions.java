package com.lcs.account.user.exception;

import com.lcs.account.shared.error.DomainException;
import com.lcs.account.shared.error.ProblemType;
import org.springframework.http.HttpStatus;

public class UserExceptions {

    public static class EmailTakenException extends DomainException {
        public EmailTakenException() {
            super(ProblemType.EMAIL_TAKEN, HttpStatus.CONFLICT, "email", "An account with this e-mail already exists.");
        }
    }

    /** A password change must prove the current password first. */
    public static class CurrentPasswordWrongException extends DomainException {
        public CurrentPasswordWrongException() {
            super(
                    ProblemType.CURRENT_PASSWORD_WRONG,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "currentPassword",
                    "The current password is not right.");
        }
    }
}
