package com.lcs.account.oauth.exception;

import com.lcs.account.shared.error.DomainException;
import com.lcs.account.shared.error.ProblemType;
import org.springframework.http.HttpStatus;

public class OAuthExceptions {

    /** The client id is neither a first-party app nor an allowlisted connector with a valid metadata document. */
    public static class ClientNotFoundException extends DomainException {
        public ClientNotFoundException() {
            super(ProblemType.NOT_FOUND, HttpStatus.NOT_FOUND, "Unknown client.");
        }
    }
}
