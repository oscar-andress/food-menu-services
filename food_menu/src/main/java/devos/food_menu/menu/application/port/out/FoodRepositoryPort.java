package devos.food_menu.menu.application.port.out;

import java.util.UUID;

import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.shared.application.PageResult;

public interface FoodRepositoryPort {

    PageResult<Food> findByFoodType(UUID foodTypeId, int page, int size);

    /** Stores a new food and returns it with its generated id. */
    Food save(Food food);
}
