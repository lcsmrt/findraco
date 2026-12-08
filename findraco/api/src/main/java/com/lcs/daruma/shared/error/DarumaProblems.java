package com.lcs.daruma.shared.error;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/** The one builder of every Daruma problem body: the advice and the security entry point use it. */
public final class DarumaProblems {

    public static final String INTERNAL_DETAIL = "An internal error occurred. Please try again later.";

    /** The key the request-id filter puts in the MDC; the id travels in every problem body and log line. */
    private static final String REQUEST_ID_KEY = "requestId";

    private DarumaProblems() {}

    public static ProblemDetail of(HttpStatus status, DarumaProblemType type, String detail, @Nullable String field) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(type.uri());
        problem.setTitle(status.getReasonPhrase());
        String requestId = MDC.get(REQUEST_ID_KEY);
        if (requestId != null) {
            problem.setProperty("requestId", requestId);
        }
        if (field != null) {
            problem.setProperty("field", field);
        }
        return problem;
    }

    public static ProblemDetail of(HttpStatus status, DarumaProblemType type, String detail) {
        return of(status, type, detail, null);
    }

    public static ProblemDetail of(DarumaException exception) {
        return of(exception.status(), exception.type(), exception.getMessage(), exception.field());
    }

    /** A problem the framework raised, typed by its status alone; a 5xx always carries the fixed detail. */
    public static ProblemDetail forStatus(HttpStatus status, String detail) {
        return switch (status) {
            case BAD_REQUEST -> of(status, DarumaProblemType.MALFORMED_REQUEST, detail);
            case UNAUTHORIZED -> of(status, DarumaProblemType.UNAUTHENTICATED, detail);
            case FORBIDDEN -> of(status, DarumaProblemType.FORBIDDEN, detail);
            case NOT_FOUND -> of(status, DarumaProblemType.NOT_FOUND, detail);
            default ->
                status.is5xxServerError()
                        ? of(status, DarumaProblemType.INTERNAL, INTERNAL_DETAIL)
                        : of(status, DarumaProblemType.UNSUPPORTED_REQUEST, detail);
        };
    }

    public static ProblemDetail validationFailed(List<DarumaFieldProblem> errors) {
        ProblemDetail problem = of(
                HttpStatus.UNPROCESSABLE_CONTENT,
                DarumaProblemType.VALIDATION_FAILED,
                "The request has invalid fields.");
        problem.setProperty("errors", errors);
        return problem;
    }
}
