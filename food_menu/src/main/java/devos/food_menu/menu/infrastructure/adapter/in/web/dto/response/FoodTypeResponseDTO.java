package devos.food_menu.menu.infrastructure.adapter.in.web.dto.response;

import java.util.UUID;

public record FoodTypeResponseDTO(
                UUID foodTypeId,
                String foodTypeName) {
}
