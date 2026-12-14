package devos.food_menu.orders.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Tax applied to an order, as a fraction: 0.12 means 12 %. */
public record TaxRate(BigDecimal value) {

    private static final int MONEY_SCALE = 2;

    public TaxRate {
        if (value.signum() < 0 || value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("The tax rate must be between 0 and 1, but was " + value);
        }
    }

    public BigDecimal taxOf(BigDecimal amount) {
        return amount.multiply(value).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
