package devos.food_menu.orders.infrastructure.config;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import devos.food_menu.orders.domain.model.TaxRate;

@Configuration
public class OrdersConfig {

    @Bean
    public TaxRate taxRate(@Value("${orders.tax-rate}") BigDecimal value) {
        return new TaxRate(value);
    }
}
