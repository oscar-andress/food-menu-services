package devos.food_menu.orders.domain.exception;

/** The order breaks a business rule. */
public class InvalidOrderException extends RuntimeException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
