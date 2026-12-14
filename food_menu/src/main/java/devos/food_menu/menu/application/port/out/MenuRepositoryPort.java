package devos.food_menu.menu.application.port.out;

import java.util.Optional;
import java.util.UUID;

import devos.food_menu.menu.domain.model.Menu;

public interface MenuRepositoryPort {

    Optional<Menu> findById(UUID menuId);
}
