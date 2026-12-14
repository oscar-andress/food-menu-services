package devos.food_menu.orders.infrastructure.adapter.out.persistence.mapper;

import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderLine;
import devos.food_menu.orders.domain.model.OrderStatus;
import devos.food_menu.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;
import devos.food_menu.orders.infrastructure.adapter.out.persistence.entity.OrderLineEntity;

public final class OrderPersistenceMapper {

    private OrderPersistenceMapper() {
    }

    public static Order toDomain(OrderEntity entity) {
        return new Order(entity.getOrderId(), entity.getOrderNumber(), entity.getOrderDate(),
                entity.getOrderSubtotal(), entity.getOrderTax(), entity.getOrderTotal(),
                OrderStatus.valueOf(entity.getStatus()),
                entity.getLines().stream().map(OrderPersistenceMapper::toDomain).toList());
    }

    public static OrderEntity toNewEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setOrderDate(order.date());
        entity.setOrderSubtotal(order.subtotal());
        entity.setOrderTax(order.tax());
        entity.setOrderTotal(order.total());
        entity.setStatus(order.status().name());
        order.lines().stream().map(OrderPersistenceMapper::toNewEntity).forEach(entity::addLine);
        return entity;
    }

    private static OrderLine toDomain(OrderLineEntity entity) {
        return new OrderLine(entity.getOrderLineId(), entity.getFoodId(), entity.getQuantity(), entity.getPrice());
    }

    private static OrderLineEntity toNewEntity(OrderLine line) {
        OrderLineEntity entity = new OrderLineEntity();
        entity.setFoodId(line.foodId());
        entity.setQuantity(line.quantity());
        entity.setPrice(line.price());
        return entity;
    }
}
