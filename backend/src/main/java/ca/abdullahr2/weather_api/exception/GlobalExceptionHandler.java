package ca.abdullahr2.weather_api.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/**
 * Turns exceptions from any controller into consistent JSON errors (RFC 9457 ProblemDetail):
 * { "type": ..., "title": ..., "status": 404, "detail": "...", "instance": "/api/weather" }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LocationNotFoundException.class)
    public ProblemDetail handleNotFound(LocationNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Location not found", ex.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "Missing required parameter '" + ex.getParameterName() + "'");
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleValidation(HandlerMethodValidationException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", "Please enter a location to search for");
    }

    /** Open-Meteo is down, timed out, or returned an error. */
    @ExceptionHandler(RestClientException.class)
    public ProblemDetail handleUpstream(RestClientException ex) {
        log.warn("Weather provider call failed", ex);
        return problem(HttpStatus.BAD_GATEWAY, "Weather service unavailable",
                "The weather provider could not be reached. Please try again shortly.");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
