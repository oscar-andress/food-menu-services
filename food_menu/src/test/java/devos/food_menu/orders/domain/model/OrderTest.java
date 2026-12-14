package devos.food_menu.orders.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import devos.food_menu.orders.domain.exception.InvalidOrderException;

class OrderTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 3, 10, 12, 0);
    private static final TaxRate TAX_RATE = new TaxRate(new BigDecimal("0.12"));

    @Test
    void calculatesItsAmountsFromItsLines() {
        Order order = Order.place(NOW, List.of(OrderLine.createNew(food("4.50"), 2),
                OrderLine.createNew(food("1.25"), 3)), TAX_RATE);

        assertThat(order.subtotal()).isEqualTo("12.75");
        assertThat(order.tax()).isEqualTo("1.53");
        assertThat(order.total()).isEqualTo("14.28");
    }

    @Test
    void needsAtLeastOneLine() {
        assertThatThrownBy(() -> Order.place(NOW, List.of(), TAX_RATE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsALineWithoutAPositiveQuantity(int quantity) {
        assertThatThrownBy(() -> OrderLine.createNew(food("1.00"), quantity))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void acceptsALineWithASingleUnit() {
        assertThat(OrderLine.createNew(food("1.00"), 1).quantity()).isEqualTo(1);
    }

    private static FoodSnapshot food(String price) {
        return new FoodSnapshot(UUID.randomUUID(), "Locro", new BigDecimal(price));
    }
}
