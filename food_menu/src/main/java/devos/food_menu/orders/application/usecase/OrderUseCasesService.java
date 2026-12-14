package devos.food_menu.orders.application.usecase;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devos.food_menu.orders.application.port.in.OrderSearch;
import devos.food_menu.orders.application.port.in.OrderUseCases;
import devos.food_menu.orders.application.port.in.OrderView;
import devos.food_menu.orders.application.port.in.PlaceOrderCommand;
import devos.food_menu.orders.application.port.out.FoodCatalogPort;
import devos.food_menu.orders.application.port.out.OrderRepositoryPort;
import devos.food_menu.orders.domain.exception.OrderNotFoundException;
import devos.food_menu.orders.domain.exception.UnknownFoodException;
import devos.food_menu.orders.domain.model.FoodSnapshot;
import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderLine;
import devos.food_menu.orders.domain.model.OrderStatus;
import devos.food_menu.orders.domain.model.TaxRate;
import devos.food_menu.shared.application.PageResult;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderUseCasesService implements OrderUseCases {

    private final OrderRepositoryPort orderRepository;
    private final FoodCatalogPort foodCatalog;
    private final TaxRate taxRate;
    private final Clock clock;

    @Override
    @Transactional
    public OrderView placeOrder(PlaceOrderCommand command) {
        Map<UUID, FoodSnapshot> foods = findOrderedFoods(command);
        List<OrderLine> lines = command.lines().stream()
                .map(line -> OrderLine.createNew(foods.get(line.foodId()), line.quantity()))
                .toList();

        Order created = orderRepository.create(Order.place(LocalDateTime.now(clock), lines, taxRate));
        return new OrderView(created, foods);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderView getOrder(UUID orderId) {
        Order order = findOrder(orderId);

        return new OrderView(order, findFoodsOf(List.of(order)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<OrderView> searchOrders(OrderSearch search) {
        PageResult<Order> orders = orderRepository.findByDateBetween(search.from().atStartOfDay(),
                search.to().plusDays(1).atStartOfDay(), search.statuses(), search.page(), search.size());
        Map<UUID, FoodSnapshot> foods = findFoodsOf(orders.content());

        return orders.map(order -> new OrderView(order, foods));
    }

    @Override
    @Transactional
    public Order changeStatus(UUID orderId, OrderStatus newStatus) {
        Order updated = findOrder(orderId).withStatus(newStatus);
        orderRepository.updateStatus(orderId, newStatus);

        return updated;
    }

    private Map<UUID, FoodSnapshot> findOrderedFoods(PlaceOrderCommand command) {
        Set<UUID> orderedIds = command.lines().stream()
                .map(PlaceOrderCommand.Line::foodId)
                .collect(Collectors.toSet());
        Map<UUID, FoodSnapshot> foods = foodCatalog.findByIds(orderedIds);
        Set<UUID> unknownIds = new HashSet<>(orderedIds);
        unknownIds.removeAll(foods.keySet());
        if (!unknownIds.isEmpty()) {
            throw new UnknownFoodException(unknownIds);
        }
        return foods;
    }

    private Order findOrder(UUID orderId) {
        return orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    /** One lookup for all the orders, so listing a page does not query the menu once per line. */
    private Map<UUID, FoodSnapshot> findFoodsOf(List<Order> orders) {
        Set<UUID> foodIds = orders.stream()
                .flatMap(order -> order.lines().stream())
                .map(OrderLine::foodId)
                .collect(Collectors.toSet());

        return foodCatalog.findByIds(foodIds);
    }
}
