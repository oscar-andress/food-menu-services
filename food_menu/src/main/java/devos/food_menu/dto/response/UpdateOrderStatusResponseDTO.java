package devos.food_menu.dto.response;

import java.util.UUID;

public record UpdateOrderStatusResponseDTO (
    UUID orderId,
    String status
) {}
