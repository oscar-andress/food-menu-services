package devos.food_menu.shared.infrastructure.web;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletRequest;

/** Body of every error answered by the API. */
public record ErrorResponse(String timestamp, int status, String message, String errorCode, String path) {

    public static ResponseEntity<ErrorResponse> entity(HttpStatusCode status, String message, String errorCode,
                                                       HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponse(
                LocalDateTime.now().toString(), status.value(), message, errorCode, request.getRequestURI()));
    }
}
