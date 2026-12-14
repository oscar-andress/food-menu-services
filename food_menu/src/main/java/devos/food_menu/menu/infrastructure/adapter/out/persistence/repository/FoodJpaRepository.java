package devos.food_menu.menu.infrastructure.adapter.out.persistence.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.FoodEntity;

public interface FoodJpaRepository extends JpaRepository<FoodEntity, UUID> {

    Page<FoodEntity> findByFoodTypeId(UUID foodTypeId, Pageable pageable);
}
