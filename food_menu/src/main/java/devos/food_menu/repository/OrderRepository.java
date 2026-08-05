package devos.food_menu.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import devos.food_menu.entity.Order;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    //@EntityGraph(attributePaths = "orderDetails")
    Page<Order> findByOrderDateBetweenAndStatusInOrderByOrderDateAsc(LocalDateTime initialDate, 
                                                                     LocalDateTime endDate,
                                                                     List<String> status,
                                                                     Pageable pageable);

    //@EntityGraph(attributePaths = "orderDetails")
    Page<Order> findByOrderDateBetweenOrderByOrderDateAsc(LocalDateTime initialDate, 
                                                          LocalDateTime endDate,
                                                          Pageable pageable);

    @Query("""
            SELECT o 
            FROM Order o 
            JOIN FETCH o.orderDetails od 
            JOIN FETCH od.food 
            WHERE o.id = :orderId
        """)
    Optional<Order> findByIdWithDetailsAndFood(@Param("orderId") UUID orderId);
}
