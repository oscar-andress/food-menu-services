package devos.food_menu.menu.infrastructure.adapter.in.web.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import devos.food_menu.menu.domain.exception.MenuNotFoundException;
import devos.food_menu.shared.infrastructure.web.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Must run before the global fallback, which also matches these exceptions. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MenuExceptionHandler {

    private static final String MENU_NOT_FOUND = "MENU_NOT_FOUND";

    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMenuNotFound(MenuNotFoundException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status, ex.getMessage(), MENU_NOT_FOUND, request.getRequestURI()));
    }
}
