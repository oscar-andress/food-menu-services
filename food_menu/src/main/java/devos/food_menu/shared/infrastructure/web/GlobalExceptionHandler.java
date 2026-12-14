package devos.food_menu.shared.infrastructure.web;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;

/** Invalid requests, and the fallback for errors that no bounded context translates in its own handler. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String INVALID_REQUEST = "INVALID_REQUEST";
    private static final String REQUEST_REJECTED = "REQUEST_REJECTED";
    private static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidBody(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        String message = ex.getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));
        return invalidRequest(message, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleInvalidParameters(HandlerMethodValidationException ex,
                                                                 HttpServletRequest request) {
        String message = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> result.getMethodParameter().getParameterName() + ": "
                                + error.getDefaultMessage()))
                .sorted()
                .collect(Collectors.joining("; "));
        return invalidRequest(message, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleWrongType(MethodArgumentTypeMismatchException ex,
                                                         HttpServletRequest request) {
        return invalidRequest(ex.getName() + ": invalid value", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex,
                                                              HttpServletRequest request) {
        return invalidRequest("The request body is missing or malformed", request);
    }

    /** The cause goes to the log, never to the client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        if (ex instanceof org.springframework.web.ErrorResponse rejection) {
            return handleRejectedBySpring(rejection, request);
        }
        LOG.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return ErrorResponse.entity(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", INTERNAL_ERROR,
                request);
    }

    /** Unknown routes, unsupported methods or media types: Spring already knows the right status. */
    private static ResponseEntity<ErrorResponse> handleRejectedBySpring(
            org.springframework.web.ErrorResponse rejection, HttpServletRequest request) {
        HttpStatusCode status = rejection.getStatusCode();
        return ErrorResponse.entity(status, rejection.getBody().getTitle(), REQUEST_REJECTED, request);
    }

    private static ResponseEntity<ErrorResponse> invalidRequest(String message, HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.BAD_REQUEST, message, INVALID_REQUEST, request);
    }
}
