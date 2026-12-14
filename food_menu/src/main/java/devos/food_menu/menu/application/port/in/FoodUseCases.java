package devos.food_menu.menu.application.port.in;

import java.util.UUID;

import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.shared.application.PageResult;

public interface FoodUseCases {

    PageResult<Food> listFoods(UUID foodTypeId, int page, int size);

    Food createFood(CreateFoodCommand command);
}
