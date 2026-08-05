package devos.food_menu.mapper;

import java.util.List;

import devos.food_menu.dto.request.OrderRequestDTO;
import devos.food_menu.dto.response.OrderDetailResponseDTO;
import devos.food_menu.dto.response.OrderResponseDTO;
import devos.food_menu.dto.response.UpdateOrderStatusResponseDTO;
import devos.food_menu.entity.Order;

public class OrderMapper {
    public static Order toOrder(OrderRequestDTO request) {
        Order order = new Order();
        order.setOrderTotal(request.orderTotal());
        order.setOrderSubtotal(request.orderSubtotal());
        order.setOrderTax(request.orderTax());
        return order;
    }

    public static OrderResponseDTO toOrderResponseDTO(Order order, List<OrderDetailResponseDTO> orderDesatils) {
        return new OrderResponseDTO(
                order.getOrderId(),
                order.getOrderNumber(),
                order.getOrderDate(),
                order.getOrderTotal(),
                order.getOrderSubtotal(),
                order.getOrderTax(),
                order.getStatus(),
                orderDesatils);
    }

    public static UpdateOrderStatusResponseDTO toUpdateOrderResponseDTO (Order order) {
        return new UpdateOrderStatusResponseDTO(
            order.getOrderId(),
            order.getStatus()
        );
    }
}
