package devos.food_menu.orders.infrastructure.adapter.in.web.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import devos.food_menu.orders.domain.exception.OrderNotFoundException;
import devos.food_menu.shared.infrastructure.web.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Must run before the global fallback, which also matches these exceptions. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OrderExceptionHandler {

    private static final String ORDER_NOT_FOUND = "ORDER_NOT_FOUND";

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleOrderNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status, ex.getMessage(), ORDER_NOT_FOUND, request.getRequestURI()));
    }
}
