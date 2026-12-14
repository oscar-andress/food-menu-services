package devos.food_menu.orders.domain.exception;

import java.time.LocalDate;

public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException(LocalDate from, LocalDate to) {
        super("The initial date " + from + " is after the end date " + to);
    }
}
