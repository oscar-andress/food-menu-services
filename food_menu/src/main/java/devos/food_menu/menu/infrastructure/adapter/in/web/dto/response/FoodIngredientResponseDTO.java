package devos.food_menu.menu.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record FoodIngredientResponseDTO(
        UUID foodId,
        UUID ingredientId,
        String ingredientName,
        BigDecimal ingredientWeightKg) {
}
