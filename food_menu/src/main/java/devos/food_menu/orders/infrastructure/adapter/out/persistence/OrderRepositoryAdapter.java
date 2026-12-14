package devos.food_menu.orders.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import devos.food_menu.orders.application.port.out.OrderRepositoryPort;
import devos.food_menu.orders.domain.model.Order;
import devos.food_menu.orders.domain.model.OrderStatus;
import devos.food_menu.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;
import devos.food_menu.orders.infrastructure.adapter.out.persistence.mapper.OrderPersistenceMapper;
import devos.food_menu.orders.infrastructure.adapter.out.persistence.repository.OrderJpaRepository;
import devos.food_menu.shared.application.PageResult;
import devos.food_menu.shared.infrastructure.persistence.PageResults;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository orderJpaRepository;
    private final EntityManager entityManager;

    @Override
    public Order create(Order order) {
        OrderEntity saved = orderJpaRepository.saveAndFlush(OrderPersistenceMapper.toNewEntity(order));
        // Reads back the order number that the database generated.
        entityManager.refresh(saved);
        return OrderPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Order> findById(UUID orderId) {
        return orderJpaRepository.findById(orderId).map(OrderPersistenceMapper::toDomain);
    }

    /** Lines load lazily in batches (hibernate.default_batch_fetch_size), not one query per order. */
    @Override
    public PageResult<Order> findByDateBetween(LocalDateTime from, LocalDateTime to, Set<OrderStatus> statuses,
                                               int page, int size) {
        return PageResults.from(findEntities(from, to, statuses, PageRequest.of(page, size))
                .map(OrderPersistenceMapper::toDomain));
    }

    @Override
    public void updateStatus(UUID orderId, OrderStatus status) {
        orderJpaRepository.getReferenceById(orderId).setStatus(status.name());
    }

    private Page<OrderEntity> findEntities(LocalDateTime from, LocalDateTime to, Set<OrderStatus> statuses,
                                           Pageable pageable) {
        if (statuses.isEmpty()) {
            return orderJpaRepository.findByOrderDateBetweenOrderByOrderDateAsc(from, to, pageable);
        }
        return orderJpaRepository.findByOrderDateBetweenAndStatusInOrderByOrderDateAsc(from, to,
                statuses.stream().map(OrderStatus::name).toList(), pageable);
    }
}
