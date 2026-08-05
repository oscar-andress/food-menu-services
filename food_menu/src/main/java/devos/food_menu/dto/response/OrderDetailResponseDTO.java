package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderDetailResponseDTO(
        UUID orderDetailId,
        UUID orderId,
        UUID foodId,
        int quantity,
        BigDecimal price,
        String foodName) {
}
