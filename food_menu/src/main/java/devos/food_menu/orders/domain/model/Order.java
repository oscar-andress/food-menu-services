package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** A customer order. Its id and number are null until the repository stores it. */
public record Order(UUID id, String number, LocalDateTime date, BigDecimal subtotal, BigDecimal tax,
                    BigDecimal total, OrderStatus status, List<OrderLine> lines) {

    public Order {
        lines = List.copyOf(lines);
    }

    public static Order place(LocalDateTime date, BigDecimal subtotal, BigDecimal tax, BigDecimal total,
                              List<OrderLine> lines) {
        return new Order(null, null, date, subtotal, tax, total, OrderStatus.PENDING, lines);
    }

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, number, date, subtotal, tax, total, newStatus, lines);
    }
}
