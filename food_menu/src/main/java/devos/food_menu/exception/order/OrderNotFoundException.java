package devos.food_menu.exception.order;

public class OrderNotFoundException extends OrderException {

    public OrderNotFoundException(String message) {
        super(message, "ORDER_NOT_FOUND");
    }

}
