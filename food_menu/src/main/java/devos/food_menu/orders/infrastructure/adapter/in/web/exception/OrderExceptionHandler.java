package devos.food_menu.orders.infrastructure.adapter.in.web.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import devos.food_menu.orders.domain.exception.InvalidDateRangeException;
import devos.food_menu.orders.domain.exception.InvalidOrderException;
import devos.food_menu.orders.domain.exception.OrderNotFoundException;
import devos.food_menu.orders.domain.exception.UnknownFoodException;
import devos.food_menu.shared.infrastructure.web.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Must run before the global fallback, which also matches these exceptions. */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OrderExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.NOT_FOUND, ex.getMessage(), "ORDER_NOT_FOUND", request);
    }

    @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ErrorResponse> handleInvalidOrder(InvalidOrderException ex, HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.BAD_REQUEST, ex.getMessage(), "INVALID_ORDER", request);
    }

    @ExceptionHandler(UnknownFoodException.class)
    public ResponseEntity<ErrorResponse> handleUnknownFood(UnknownFoodException ex, HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.BAD_REQUEST, ex.getMessage(), "UNKNOWN_FOOD", request);
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDates(InvalidDateRangeException ex,
                                                            HttpServletRequest request) {
        return ErrorResponse.entity(HttpStatus.BAD_REQUEST, ex.getMessage(), "INVALID_DATE_RANGE", request);
    }
}
