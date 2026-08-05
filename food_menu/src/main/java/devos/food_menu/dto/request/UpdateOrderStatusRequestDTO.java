package devos.food_menu.dto.request;

import java.util.UUID;

import devos.food_menu.enums.OrderStatus;

public record UpdateOrderStatusRequestDTO (
    UUID orderId,
    OrderStatus orderStatus
) {}
