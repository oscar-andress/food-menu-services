package devos.food_menu.orders.application.port.in;

import java.util.UUID;

import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderStatus;
import devos.food_menu.shared.application.PageResult;

public interface OrderUseCases {

    OrderView placeOrder(PlaceOrderCommand command);

    OrderView getOrder(UUID orderId);

    PageResult<OrderView> searchOrders(OrderSearch search);

    Order changeStatus(UUID orderId, OrderStatus newStatus);
}
