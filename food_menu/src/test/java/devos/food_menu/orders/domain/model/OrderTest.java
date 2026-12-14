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

    @Test
    void needsAtLeastOneLine() {
        assertThatThrownBy(() -> Order.place(NOW, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, List.of()))
                .isInstanceOf(InvalidOrderException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsALineWithoutAPositiveQuantity(int quantity) {
        assertThatThrownBy(() -> OrderLine.createNew(UUID.randomUUID(), quantity, BigDecimal.ONE))
                .isInstanceOf(InvalidOrderException.class);
    }

    @Test
    void acceptsALineWithASingleUnit() {
        assertThat(OrderLine.createNew(UUID.randomUUID(), 1, BigDecimal.ONE).quantity()).isEqualTo(1);
    }
}
