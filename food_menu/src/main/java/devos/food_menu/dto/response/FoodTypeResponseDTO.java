package devos.food_menu.dto.response;

import java.util.UUID;

public record FoodTypeResponseDTO(
                UUID foodTypeId,
                String foodTypeName) {
}
