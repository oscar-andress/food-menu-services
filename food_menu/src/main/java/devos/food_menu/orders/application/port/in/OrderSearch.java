package devos.food_menu.orders.application.port.in;

import java.time.LocalDate;
import java.util.Set;

import devos.food_menu.orders.domain.model.OrderStatus;

/** Orders between two dates, both included. An empty set of statuses means any status. */
public record OrderSearch(LocalDate from, LocalDate to, Set<OrderStatus> statuses, int page, int size) {

    public OrderSearch {
        statuses = Set.copyOf(statuses);
    }
}
