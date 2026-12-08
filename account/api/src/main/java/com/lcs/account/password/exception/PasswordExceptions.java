package com.lcs.account.password.exception;

import com.lcs.account.shared.error.DomainException;
import com.lcs.account.shared.error.ProblemType;
import org.springframework.http.HttpStatus;

public class PasswordExceptions {

    public static class InvalidPasswordResetTokenException extends DomainException {
        public InvalidPasswordResetTokenException() {
            super(
                    ProblemType.RESET_TOKEN_INVALID,
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "token",
                    "This password reset link is invalid or has expired.");
        }
    }
}
