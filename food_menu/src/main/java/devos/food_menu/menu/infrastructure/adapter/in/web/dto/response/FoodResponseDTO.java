package devos.food_menu.menu.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record FoodResponseDTO(
        UUID foodId,
        String foodName,
        BigDecimal foodPrice,
        List<FoodIngredientResponseDTO> ingredients) {
}
