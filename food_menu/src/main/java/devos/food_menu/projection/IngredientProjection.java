package devos.food_menu.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface IngredientProjection {
    UUID getFoodId();

    UUID getIngredientId();

    String getIngredientName();

    BigDecimal getIngredientWeightKg();
}
