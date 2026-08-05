package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record IngredientProjectionResponseDTO(
        UUID foodId,
        UUID ingredientId,
        String ingredientName,
        BigDecimal ingredientWeightKg) {
}
