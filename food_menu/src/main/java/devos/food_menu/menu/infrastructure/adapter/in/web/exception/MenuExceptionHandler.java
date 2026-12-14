package devos.food_menu.menu.infrastructure.adapter.in.web.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import devos.food_menu.menu.domain.exception.MenuNotFoundException;
import devos.food_menu.menu.domain.exception.UnknownReferenceException;
import devos.food_menu.shared.infrastructure.web.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Must run before the global fallback, which also matches these exceptions. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MenuExceptionHandler {

    @ExceptionHandler(MenuNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMenuNotFound(MenuNotFoundException ex, HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.NOT_FOUND, ex.getMessage(), "MENU_NOT_FOUND", request);
    }

    @ExceptionHandler(UnknownReferenceException.class)
    public ResponseEntity<ErrorResponse> handleUnknownReference(UnknownReferenceException ex,
                                                                HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.BAD_REQUEST, ex.getMessage(), "UNKNOWN_REFERENCE", request);
    }
}
