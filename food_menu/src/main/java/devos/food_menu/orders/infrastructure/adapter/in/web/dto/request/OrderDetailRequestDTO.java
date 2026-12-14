package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderDetailRequestDTO(
        UUID orderId,
        UUID foodId,
        int quantity,
        BigDecimal price) {
}
