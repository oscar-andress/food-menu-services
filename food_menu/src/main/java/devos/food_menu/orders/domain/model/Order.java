package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import devos.food_menu.orders.domain.exception.InvalidOrderException;

/** A customer order. Its id and number are null until the repository stores it. */
public record Order(UUID id, String number, LocalDateTime date, BigDecimal subtotal, BigDecimal tax,
                    BigDecimal total, OrderStatus status, List<OrderLine> lines) {

    public Order {
        lines = List.copyOf(lines);
    }

    /** Creates a pending order and calculates its amounts from its lines. */
    public static Order place(LocalDateTime date, List<OrderLine> lines, TaxRate taxRate) {
        if (lines.isEmpty()) {
            throw new InvalidOrderException("An order must have at least one food");
        }
        BigDecimal subtotal = lines.stream().map(OrderLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = taxRate.taxOf(subtotal);

        return new Order(null, null, date, subtotal, tax, subtotal.add(tax), OrderStatus.PENDING, lines);
    }

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, number, date, subtotal, tax, total, newStatus, lines);
    }
}
