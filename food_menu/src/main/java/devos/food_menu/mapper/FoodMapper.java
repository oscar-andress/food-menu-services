package devos.food_menu.mapper;

import java.util.List;

import devos.food_menu.dto.request.CreateFoodRequestDTO;
import devos.food_menu.dto.response.CreateFoodResposeDTO;
import devos.food_menu.dto.response.CreateIngredientResponseDTO;
import devos.food_menu.dto.response.FoodProjectionResponseDTO;
import devos.food_menu.dto.response.FoodResponseDTO;
import devos.food_menu.dto.response.IngredientProjectionResponseDTO;
import devos.food_menu.entity.Food;
import devos.food_menu.projection.FoodProjection;

public class FoodMapper {
    public static FoodResponseDTO toFoodResponseDTO(Food food, List<IngredientProjectionResponseDTO> ingredients) {
        return new FoodResponseDTO(
                food.getFoodId(),
                food.getFoodName(),
                food.getFoodPrice(),
                ingredients);
    }

    public static FoodProjectionResponseDTO toFoodProjectionResponseDTO(FoodProjection food) {
        return new FoodProjectionResponseDTO(
                food.getFoodId(),
                food.getFoodName(),
                food.getFoodPrice(),
                food.getIngredientId(),
                food.getIngredientName(),
                food.getIngredientWeightKg());
    }

    public static Food  toFoodEntity(CreateFoodRequestDTO request) {
        Food food = new Food();
        food.setFoodName(request.foodName());
        food.setFoodPrice(request.foodPrice());
        food.setActive(request.active());
        food.setFoodTypeId(request.foodTypeId());
        return food;
    }

    public static CreateFoodResposeDTO 
    toCreateFoodResponseDTO(Food food, List<CreateIngredientResponseDTO> ingredients) {
        return new CreateFoodResposeDTO(
                food.getFoodId(),
                food.getFoodName(),
                food.getFoodPrice(),
                food.getFoodTypeId(),
                food.isActive(),
                ingredients);
    }
}
