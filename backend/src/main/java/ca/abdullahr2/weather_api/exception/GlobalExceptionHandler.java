package ca.abdullahr2.weather_api.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Turns exceptions from any controller into consistent JSON errors (RFC 9457 ProblemDetail):
 * { "title": ..., "status": 400, "detail": "...", "instance": "/api/...", "errors": {...} }
 *
 * "errors" (field → message) is only present for validation failures, so a form can show
 * each message next to the right input.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- 404 Not Found ----------

    @ExceptionHandler(LocationNotFoundException.class)
    public ProblemDetail handleLocationNotFound(LocationNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Location not found", ex.getMessage());
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public ProblemDetail handleRecordNotFound(RecordNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Record not found", ex.getMessage());
    }

    // ---------- 400 Bad Request ----------

    /** Our own checks: date range rules, location doesn't exist. */
    @ExceptionHandler(InvalidInputException.class)
    public ProblemDetail handleInvalidInput(InvalidInputException ex) {
        return validationProblem(ex.getErrors());
    }

    /** @Valid on a request body failed (@NotBlank, @NotNull, @Size...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleBodyValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return validationProblem(errors);
    }

    /** Missing body, broken JSON, or a date that isn't YYYY-MM-DD. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "The request body is missing or malformed. Dates must use the format YYYY-MM-DD.");
    }

    /** e.g. GET /api/requests/abc */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "'" + ex.getValue() + "' is not a valid value for '" + ex.getName() + "'");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "Missing required parameter '" + ex.getParameterName() + "'");
    }

    /** Validation on a query parameter failed, e.g. blank ?q= or ?lat=200. Uses each annotation's message. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleParamValidation(HandlerMethodValidationException ex) {
        String detail = ex.getAllErrors().stream()
                .map(e -> e.getDefaultMessage())
                .filter(m -> m != null && !m.isBlank())
                .distinct()
                .collect(java.util.stream.Collectors.joining(". "));
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", detail.isEmpty() ? "Invalid request parameters" : detail);
    }

    // ---------- 502 Bad Gateway ----------

    /** An outside API (Open-Meteo) is down, timed out, or returned an error. */
    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleUpstream(RestClientException ex) {
        log.warn("Weather provider call failed", ex);
        return problem(HttpStatus.BAD_GATEWAY, "Weather service unavailable",
                "The weather provider could not be reached. Please try again shortly.");
    }

    // ---------- 503 Service Unavailable ----------

    /** An optional integration (YouTube) is not configured or over quota. */
    @ExceptionHandler(FeatureUnavailableException.class)
    public ProblemDetail handleFeatureUnavailable(FeatureUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Feature unavailable", ex.getMessage());
    }

    // ---------- everything else ----------

    /**
     * Spring's own errors (unknown URL → 404, wrong HTTP method → 405, ...) already carry a
     * ProblemDetail, so pass those through. Anything else is a bug: log it, and return a
     * generic 500 without leaking internals (stack traces, SQL) to the client.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleOther(Exception ex) {
        if (ex instanceof ErrorResponse er) {
            return er.getBody();
        }
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error",
                "Something went wrong on our side. Please try again.");
    }

    private static ProblemDetail validationProblem(Map<String, String> errors) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed",
                errors.size() == 1 ? errors.values().iterator().next()
                                   : "Some fields are invalid. Please check the highlighted fields.");
        pd.setProperty("errors", errors);
        return pd;
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
