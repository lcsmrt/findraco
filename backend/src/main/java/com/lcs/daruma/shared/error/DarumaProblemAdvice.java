package com.lcs.daruma.shared.error;

import java.util.List;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns every exception a Daruma controller lets escape into a {@code urn:daruma:problem:*} body. It runs before
 * findraco's global advice and applies to Daruma's controllers only, so findraco's error format never reaches a
 * Daruma client and the reverse.
 */
@RestControllerAdvice(basePackages = "com.lcs.daruma")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DarumaProblemAdvice extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(DarumaProblemAdvice.class);

    @ExceptionHandler(DarumaException.class)
    public ResponseEntity<ProblemDetail> handleRule(DarumaException exception) {
        return ResponseEntity.status(exception.status()).body(DarumaProblems.of(exception));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        log.error("Unexpected error", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(DarumaProblems.of(
                        HttpStatus.INTERNAL_SERVER_ERROR, DarumaProblemType.INTERNAL, DarumaProblems.INTERNAL_DETAIL));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (exception.getBindingResult().getFieldErrors().stream().anyMatch(FieldError::isBindingFailure)) {
            return new ResponseEntity<>(
                    DarumaProblems.of(
                            HttpStatus.BAD_REQUEST, DarumaProblemType.MALFORMED_REQUEST, "A value has the wrong type."),
                    headers,
                    HttpStatus.BAD_REQUEST);
        }
        Stream<DarumaFieldProblem> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new DarumaFieldProblem(error.getField(), code(error), message(error)));
        Stream<DarumaFieldProblem> objectErrors = exception.getBindingResult().getGlobalErrors().stream()
                .map(error -> new DarumaFieldProblem(null, code(error), message(error)));
        return validationFailed(Stream.concat(fieldErrors, objectErrors).toList(), headers);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<DarumaFieldProblem> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new DarumaFieldProblem(
                                error instanceof FieldError fieldError
                                        ? fieldError.getField()
                                        : result.getMethodParameter().getParameterName(),
                                code(error),
                                message(error))))
                .toList();
        return validationFailed(errors, headers);
    }

    /** Every other Spring MVC error keeps its status and gets the problem type of that status. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        if (status.is5xxServerError()) {
            log.error("Unexpected error", exception);
        }
        String detail = exception instanceof ErrorResponse errorResponse
                        && errorResponse.getBody().getDetail() != null
                ? errorResponse.getBody().getDetail()
                : status.getReasonPhrase() + ".";
        return new ResponseEntity<>(DarumaProblems.forStatus(status, detail), headers, status);
    }

    private static ResponseEntity<Object> validationFailed(List<DarumaFieldProblem> errors, HttpHeaders headers) {
        return new ResponseEntity<>(DarumaProblems.validationFailed(errors), headers, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    private static String code(MessageSourceResolvable error) {
        String[] codes = error.getCodes();
        return codes == null || codes.length == 0 ? "Invalid" : codes[codes.length - 1];
    }

    private static String message(MessageSourceResolvable error) {
        String message = error.getDefaultMessage();
        return message != null ? message : "is invalid";
    }
}
