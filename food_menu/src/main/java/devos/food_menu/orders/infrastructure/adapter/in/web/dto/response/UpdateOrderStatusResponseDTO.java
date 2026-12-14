package devos.food_menu.orders.infrastructure.adapter.in.web.dto.response;

import java.util.UUID;

public record UpdateOrderStatusResponseDTO (
    UUID orderId,
    String status
) {}
