package devos.food_menu.orders.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class TaxRateTest {

    @ParameterizedTest
    @CsvSource({"9.00, 1.08", "1.25, 0.15", "0.04, 0.00", "0.05, 0.01", "3.79, 0.45", "1.125, 0.14"})
    void roundsTheTaxToCents(BigDecimal amount, BigDecimal expectedTax) {
        assertThat(new TaxRate(new BigDecimal("0.12")).taxOf(amount)).isEqualTo(expectedTax);
    }

    @Test
    void roundsHalfACentUp() {
        assertThat(new TaxRate(new BigDecimal("0.10")).taxOf(new BigDecimal("0.25"))).isEqualTo("0.03");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "1"})
    void acceptsTheLimits(BigDecimal value) {
        assertThatCode(() -> new TaxRate(value)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "1.01", "12"})
    void rejectsARateThatIsNotAFraction(BigDecimal value) {
        assertThatThrownBy(() -> new TaxRate(value)).isInstanceOf(IllegalArgumentException.class);
    }
}
