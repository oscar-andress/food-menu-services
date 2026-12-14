package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.util.UUID;

import devos.food_menu.orders.domain.model.OrderStatus;

public record UpdateOrderStatusRequestDTO (
    UUID orderId,
    OrderStatus orderStatus
) {}
