package devos.food_menu.menu.infrastructure.adapter.out.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.FoodTypeEntity;

public interface FoodTypeJpaRepository extends JpaRepository<FoodTypeEntity, UUID> {
}
