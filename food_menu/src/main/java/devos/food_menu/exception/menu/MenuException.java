package devos.food_menu.exception.menu;

public class MenuException extends RuntimeException {

    private final String errorCode;

    protected MenuException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
