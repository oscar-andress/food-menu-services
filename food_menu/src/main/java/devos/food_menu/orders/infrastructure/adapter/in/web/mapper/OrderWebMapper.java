package devos.food_menu.orders.infrastructure.adapter.in.web.mapper;

import java.util.List;

import devos.food_menu.orders.application.port.in.OrderView;
import devos.food_menu.orders.application.port.in.PlaceOrderCommand;
import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderLine;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.request.OrderRequestDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.response.OrderDetailResponseDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.response.OrderResponseDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.response.UpdateOrderStatusResponseDTO;

public final class OrderWebMapper {

    private OrderWebMapper() {
    }

    public static PlaceOrderCommand toCommand(OrderRequestDTO request) {
        return new PlaceOrderCommand(request.orderSubtotal(), request.orderTax(), request.orderTotal(),
                request.orderDetails().stream()
                        .map(detail -> new PlaceOrderCommand.Line(detail.foodId(), detail.quantity(), detail.price()))
                        .toList());
    }

    // The current contract returns no details when an order is created.
    public static OrderResponseDTO toCreatedResponse(Order order) {
        return toResponse(order, List.of());
    }

    public static OrderResponseDTO toResponse(OrderView view) {
        Order order = view.order();
        return toResponse(order, order.lines().stream()
                .map(line -> toDetail(order, line, view.foodName(line.foodId())))
                .toList());
    }

    public static UpdateOrderStatusResponseDTO toStatusResponse(Order order) {
        return new UpdateOrderStatusResponseDTO(order.id(), order.status().name());
    }

    private static OrderResponseDTO toResponse(Order order, List<OrderDetailResponseDTO> details) {
        return new OrderResponseDTO(order.id(), order.number(), order.date(), order.total(), order.subtotal(),
                order.tax(), order.status().name(), details);
    }

    private static OrderDetailResponseDTO toDetail(Order order, OrderLine line, String foodName) {
        return new OrderDetailResponseDTO(line.id(), order.id(), line.foodId(), line.quantity(), line.price(),
                foodName);
    }
}
