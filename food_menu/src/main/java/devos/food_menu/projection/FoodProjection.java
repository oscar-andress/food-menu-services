package devos.food_menu.projection;

import java.math.BigDecimal;
import java.util.UUID;

public interface FoodProjection {
    UUID getFoodId();

    String getFoodName();

    BigDecimal getFoodPrice();

    UUID getIngredientId();

    String getIngredientName();

    BigDecimal getIngredientWeightKg();
}
