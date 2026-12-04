package com.lcs.daruma.mcp.exception;

import com.lcs.daruma.shared.error.DarumaException;
import com.lcs.daruma.shared.error.DarumaProblemType;
import org.springframework.http.HttpStatus;

/** What a tool call can get wrong before any rule runs: an argument Claude can fix. The message reaches Claude. */
public class DarumaMcpExceptions {

    public static class InvalidArgumentException extends DarumaException {
        public InvalidArgumentException(String argument, String detail) {
            super(DarumaProblemType.VALIDATION_FAILED, HttpStatus.UNPROCESSABLE_CONTENT, argument, detail);
        }
    }
}
