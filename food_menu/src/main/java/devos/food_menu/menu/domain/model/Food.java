package devos.food_menu.menu.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** A dish of the menu. Its id is null until the repository stores it. */
public record Food(UUID id, String name, BigDecimal price, UUID foodTypeId, boolean active,
                   List<Ingredient> ingredients) {

    public Food {
        ingredients = List.copyOf(ingredients);
    }

    public static Food createNew(String name, BigDecimal price, UUID foodTypeId, boolean active,
                                 List<Ingredient> ingredients) {
        return new Food(null, name, price, foodTypeId, active, ingredients);
    }
}
