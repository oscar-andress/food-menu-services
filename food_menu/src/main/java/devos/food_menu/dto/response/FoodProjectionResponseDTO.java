package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record FoodProjectionResponseDTO(
        UUID foodId,
        String foodName,
        BigDecimal foodPrice,
        UUID ingredientId,
        String ingredientName,
        BigDecimal ingredientWeightKg) {
}
