package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/** What the orders context needs to know about a dish, without depending on the menu context. */
public record FoodSnapshot(UUID id, String name, BigDecimal price) {
}
