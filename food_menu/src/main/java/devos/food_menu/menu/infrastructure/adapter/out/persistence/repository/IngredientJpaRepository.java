package devos.food_menu.menu.infrastructure.adapter.out.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.IngredientEntity;

public interface IngredientJpaRepository extends JpaRepository<IngredientEntity, UUID> {
}
