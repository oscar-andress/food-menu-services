package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/** A dish inside an order, with the unit price it had when ordered. Its id is null until stored. */
public record OrderLine(UUID id, UUID foodId, int quantity, BigDecimal price) {

    public static OrderLine createNew(UUID foodId, int quantity, BigDecimal price) {
        return new OrderLine(null, foodId, quantity, price);
    }
}
