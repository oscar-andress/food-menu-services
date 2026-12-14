package devos.food_menu.menu.application.port.out;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import devos.food_menu.menu.domain.model.Ingredient;

public interface IngredientRepositoryPort {

    /** Returns only the ingredients that exist. */
    List<Ingredient> findByIds(Set<UUID> ingredientIds);
}
