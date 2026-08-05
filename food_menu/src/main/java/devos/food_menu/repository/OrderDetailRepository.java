package devos.food_menu.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.entity.OrderDetail;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, UUID> {

}
