package devos.food_menu.orders.application.port.out;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderStatus;
import devos.food_menu.shared.application.PageResult;

public interface OrderRepositoryPort {

    /** Stores a new order and returns it with its generated id and number. */
    Order create(Order order);

    Optional<Order> findById(UUID orderId);

    /** Oldest first. An empty set of statuses means any status. */
    PageResult<Order> findByDateBetween(LocalDateTime from, LocalDateTime to, Set<OrderStatus> statuses,
                                        int page, int size);

    void updateStatus(UUID orderId, OrderStatus status);
}
