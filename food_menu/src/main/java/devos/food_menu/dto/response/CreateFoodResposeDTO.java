package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


public record CreateFoodResposeDTO(
    UUID foodId,
    String foodName,
    BigDecimal foodPrice,
    UUID foodTypeId,
    Boolean active,
    List<CreateIngredientResponseDTO> ingredients
) {
    
}
