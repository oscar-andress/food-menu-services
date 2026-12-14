package devos.food_menu.orders.application.port.in;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.Test;

import devos.food_menu.orders.domain.exception.InvalidDateRangeException;

class OrderSearchTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 10);

    @Test
    void acceptsASingleDay() {
        assertThat(new OrderSearch(DAY, DAY, Set.of(), 0, 10).to()).isEqualTo(DAY);
    }

    @Test
    void rejectsReversedDates() {
        assertThatThrownBy(() -> new OrderSearch(DAY, DAY.minusDays(1), Set.of(), 0, 10))
                .isInstanceOf(InvalidDateRangeException.class);
    }
}
