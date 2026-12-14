package devos.food_menu.orders.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import devos.food_menu.orders.application.port.in.OrderSearch;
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
import devos.food_menu.shared.application.PageResult;

class OrderUseCasesServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 3, 10, 12, 0);
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final FoodSnapshot LOCRO = new FoodSnapshot(UUID.randomUUID(), "Locro", new BigDecimal("4.50"));

    private final OrderRepositoryPort orderRepository = mock();
    private final FoodCatalogPort foodCatalog = mock();
    private final OrderUseCasesService service = new OrderUseCasesService(orderRepository, foodCatalog,
            Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void placesAPendingOrderDatedNow() {
        Order unsaved = new Order(null, null, NOW, new BigDecimal("9.00"), new BigDecimal("1.08"),
                new BigDecimal("10.08"), OrderStatus.PENDING,
                List.of(new OrderLine(null, LOCRO.id(), 2, LOCRO.price())));
        Order saved = storedOrder(ORDER_ID);
        when(foodCatalog.findByIds(Set.of(LOCRO.id()))).thenReturn(Map.of(LOCRO.id(), LOCRO));
        when(orderRepository.create(unsaved)).thenReturn(saved);

        Order placed = service.placeOrder(new PlaceOrderCommand(new BigDecimal("9.00"), new BigDecimal("1.08"),
                new BigDecimal("10.08"), List.of(new PlaceOrderCommand.Line(LOCRO.id(), 2, LOCRO.price()))));

        assertThat(placed).isEqualTo(saved);
    }

    @Test
    void rejectsUnknownFoodsAndNamesOnlyThose() {
        UUID unknownId = UUID.randomUUID();
        when(foodCatalog.findByIds(Set.of(LOCRO.id(), unknownId))).thenReturn(Map.of(LOCRO.id(), LOCRO));

        assertThatThrownBy(() -> service.placeOrder(new PlaceOrderCommand(BigDecimal.ONE, BigDecimal.ZERO,
                BigDecimal.ONE, List.of(new PlaceOrderCommand.Line(LOCRO.id(), 1, BigDecimal.ONE),
                new PlaceOrderCommand.Line(unknownId, 1, BigDecimal.ONE)))))
                .isInstanceOf(UnknownFoodException.class)
                .hasMessage("Unknown foods: [" + unknownId + "]");
        verify(orderRepository, never()).create(any());
    }

    @Test
    void returnsAnOrderWithTheNamesOfItsFoods() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(ORDER_ID)));
        when(foodCatalog.findByIds(Set.of(LOCRO.id()))).thenReturn(Map.of(LOCRO.id(), LOCRO));

        OrderView view = service.getOrder(ORDER_ID);

        assertThat(view.order()).isEqualTo(storedOrder(ORDER_ID));
        assertThat(view.foodName(LOCRO.id())).isEqualTo("Locro");
    }

    @Test
    void failsToReturnAnUnknownOrder() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getOrder(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(ORDER_ID.toString());
    }

    @Test
    void searchesWholeDaysAndLooksUpFoodsOnlyOnce() {
        List<Order> orders = List.of(storedOrder(ORDER_ID), storedOrder(UUID.randomUUID()));
        when(orderRepository.findByDateBetween(LocalDateTime.of(2026, 3, 10, 0, 0), LocalDateTime.of(2026, 3, 12, 0, 0),
                Set.of(OrderStatus.PENDING), 0, 10)).thenReturn(new PageResult<>(orders, 0, 10, 2, 1));
        when(foodCatalog.findByIds(Set.of(LOCRO.id()))).thenReturn(Map.of(LOCRO.id(), LOCRO));

        PageResult<OrderView> result = service.searchOrders(new OrderSearch(LocalDate.of(2026, 3, 10),
                LocalDate.of(2026, 3, 11), Set.of(OrderStatus.PENDING), 0, 10));

        assertThat(result.map(OrderView::order)).isEqualTo(new PageResult<>(orders, 0, 10, 2, 1));
        assertThat(result.content()).allSatisfy(view -> assertThat(view.foodName(LOCRO.id())).isEqualTo("Locro"));
        verify(foodCatalog, times(1)).findByIds(any());
    }

    @Test
    void changesOnlyTheStatusOfAnOrder() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder(ORDER_ID)));

        Order updated = service.changeStatus(ORDER_ID, OrderStatus.COMPLETED);

        assertThat(updated.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(updated.withStatus(OrderStatus.PENDING)).isEqualTo(storedOrder(ORDER_ID));
        verify(orderRepository).updateStatus(ORDER_ID, OrderStatus.COMPLETED);
    }

    @Test
    void failsToChangeTheStatusOfAnUnknownOrder() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeStatus(ORDER_ID, OrderStatus.COMPLETED))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(ORDER_ID.toString());
        verify(orderRepository, never()).updateStatus(any(), any());
    }

    private static Order storedOrder(UUID orderId) {
        UUID lineId = new UUID(0, 1);
        return new Order(orderId, "7", NOW, new BigDecimal("9.00"), new BigDecimal("1.08"), new BigDecimal("10.08"),
                OrderStatus.PENDING, List.of(new OrderLine(lineId, LOCRO.id(), 2, LOCRO.price())));
    }
}
