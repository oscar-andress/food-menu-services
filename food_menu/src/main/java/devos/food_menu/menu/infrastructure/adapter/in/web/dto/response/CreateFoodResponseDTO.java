package devos.food_menu.menu.infrastructure.adapter.in.web.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


public record CreateFoodResponseDTO(
    UUID foodId,
    String foodName,
    BigDecimal foodPrice,
    UUID foodTypeId,
    Boolean active,
    List<CreateIngredientResponseDTO> ingredients
) {
    
}
