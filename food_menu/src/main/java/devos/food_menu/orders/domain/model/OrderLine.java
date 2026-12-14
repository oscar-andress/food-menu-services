package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

import devos.food_menu.orders.domain.exception.InvalidOrderException;

/** A dish inside an order, with the unit price it had when ordered. Its id is null until stored. */
public record OrderLine(UUID id, UUID foodId, int quantity, BigDecimal price) {

    public static OrderLine createNew(FoodSnapshot food, int quantity) {
        if (quantity <= 0) {
            throw new InvalidOrderException("The quantity of a food must be greater than zero");
        }
        return new OrderLine(null, food.id(), quantity, food.price());
    }

    public BigDecimal amount() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
