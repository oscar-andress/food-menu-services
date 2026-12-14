package devos.food_menu.orders.application.port.in;

import java.util.List;
import java.util.UUID;

/** Carries no prices on purpose: the order takes them from the food catalog. */
public record PlaceOrderCommand(List<Line> lines) {

    public record Line(UUID foodId, int quantity) {
    }
}
