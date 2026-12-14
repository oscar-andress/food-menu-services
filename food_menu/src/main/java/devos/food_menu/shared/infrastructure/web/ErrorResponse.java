package devos.food_menu.shared.infrastructure.web;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

public record ErrorResponse(String timestamp, int status, String message, String errorCode, String path) {

    public static ErrorResponse of(HttpStatus status, String message, String errorCode, String path) {
        return new ErrorResponse(LocalDateTime.now().toString(), status.value(), message, errorCode, path);
    }
}
