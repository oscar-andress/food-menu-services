package devos.food_menu.exception.order;

public class OrderException extends RuntimeException {
    private final String errorCode;

    protected OrderException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
