package devos.food_menu.menu.infrastructure.adapter.out.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.MenuEntity;

public interface MenuJpaRepository extends JpaRepository<MenuEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "foodTypes")
    Optional<MenuEntity> findById(UUID id);
}
