package devos.food_menu.menu.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record Ingredient(UUID id, String name, BigDecimal weightKg) {
}
