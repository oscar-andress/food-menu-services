package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record OrderDetailRequestDTO(
        @NotNull(message = "The food ID is required") UUID foodId,
        int quantity,
        BigDecimal price) {
}
