package devos.food_menu.orders.infrastructure.adapter.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.orders.infrastructure.adapter.out.persistence.entity.OrderEntity;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

    Page<OrderEntity> findByOrderDateBetweenOrderByOrderDateAsc(
            LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<OrderEntity> findByOrderDateBetweenAndStatusInOrderByOrderDateAsc(
            LocalDateTime from, LocalDateTime to, Collection<String> statuses, Pageable pageable);
}
