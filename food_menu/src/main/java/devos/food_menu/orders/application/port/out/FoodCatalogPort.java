package devos.food_menu.orders.application.port.out;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import devos.food_menu.orders.domain.model.FoodSnapshot;

/** Anti-corruption layer towards the menu context. */
public interface FoodCatalogPort {

    /** Returns the existing foods indexed by id; unknown ids are simply absent. */
    Map<UUID, FoodSnapshot> findByIds(Set<UUID> foodIds);
}
