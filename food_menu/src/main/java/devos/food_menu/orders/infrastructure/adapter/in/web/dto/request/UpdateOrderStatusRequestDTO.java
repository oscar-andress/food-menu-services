package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.util.UUID;

import devos.food_menu.orders.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequestDTO(
        @NotNull(message = "The order ID is required") UUID orderId,
        @NotNull(message = "The order status is required") OrderStatus orderStatus) {
}
