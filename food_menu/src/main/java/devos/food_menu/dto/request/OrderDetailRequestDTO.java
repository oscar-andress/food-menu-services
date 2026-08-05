package devos.food_menu.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderDetailRequestDTO(
        UUID orderId,
        UUID foodId,
        int quantity,
        BigDecimal price) {
}
