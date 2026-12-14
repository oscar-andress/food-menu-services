package devos.food_menu.orders.application.port.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PlaceOrderCommand(BigDecimal subtotal, BigDecimal tax, BigDecimal total, List<Line> lines) {

    public record Line(UUID foodId, int quantity, BigDecimal price) {
    }
}
