package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import devos.food_menu.orders.domain.model.OrderStatus;

/** Statuses accepted by the order search. ALL is a filter of the API, not a status of an order. */
public enum OrderStatusFilter {
    ALL(null),
    PENDING(OrderStatus.PENDING),
    PREPARING(OrderStatus.PREPARING),
    COMPLETED(OrderStatus.COMPLETED);

    private final OrderStatus status;

    OrderStatusFilter(OrderStatus status) {
        this.status = status;
    }

    /** ALL on its own gives an empty set (any status); combined with others it is ignored. */
    public static Set<OrderStatus> toStatuses(List<OrderStatusFilter> filters) {
        return filters.stream()
                .map(filter -> filter.status)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
