package devos.food_menu.orders.infrastructure.adapter.in.web.dto.response;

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
