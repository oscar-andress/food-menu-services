package devos.food_menu.repository;

import devos.food_menu.entity.Menu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MenuRepository extends JpaRepository<Menu, UUID> {

    @EntityGraph(attributePaths = { "foodTypes" })
    Optional<Menu> findById(UUID id);
}
