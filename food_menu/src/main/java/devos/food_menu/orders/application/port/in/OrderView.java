package devos.food_menu.orders.application.port.in;

import java.util.Map;
import java.util.UUID;

import devos.food_menu.orders.domain.model.FoodSnapshot;
import devos.food_menu.orders.domain.model.Order;

/** An order together with the dishes its lines refer to. */
public record OrderView(Order order, Map<UUID, FoodSnapshot> foods) {

    public String foodName(UUID foodId) {
        return foods.get(foodId).name();
    }
}
