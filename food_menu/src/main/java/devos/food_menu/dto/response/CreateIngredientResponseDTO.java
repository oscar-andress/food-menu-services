package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateIngredientResponseDTO (
    UUID ingredientId,
    String ingredientName,
    BigDecimal ingredientWeightKg
) {
    
}
