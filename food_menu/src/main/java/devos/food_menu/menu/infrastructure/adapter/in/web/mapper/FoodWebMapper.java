package devos.food_menu.menu.infrastructure.adapter.in.web.mapper;

import java.util.List;
import java.util.UUID;

import devos.food_menu.menu.application.port.in.CreateFoodCommand;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.request.CreateFoodRequestDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.CreateFoodResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.CreateIngredientResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.FoodIngredientResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.FoodResponseDTO;

public final class FoodWebMapper {

    private FoodWebMapper() {
    }

    public static CreateFoodCommand toCommand(CreateFoodRequestDTO request) {
        return new CreateFoodCommand(request.foodName(), request.foodPrice(), request.foodTypeId(),
                request.active(), request.ingredientIds());
    }

    public static FoodResponseDTO toResponse(Food food) {
        return new FoodResponseDTO(food.id(), food.name(), food.price(), toFoodIngredients(food));
    }

    public static CreateFoodResponseDTO toCreatedResponse(Food food) {
        return new CreateFoodResponseDTO(food.id(), food.name(), food.price(), food.foodTypeId(), food.active(),
                food.ingredients().stream().map(FoodWebMapper::toCreatedIngredient).toList());
    }

    // The current contract returns null, not [], when a food has no ingredients.
    private static List<FoodIngredientResponseDTO> toFoodIngredients(Food food) {
        if (food.ingredients().isEmpty()) {
            return null;
        }
        return food.ingredients().stream().map(ingredient -> toFoodIngredient(food.id(), ingredient)).toList();
    }

    private static FoodIngredientResponseDTO toFoodIngredient(UUID foodId, Ingredient ingredient) {
        return new FoodIngredientResponseDTO(foodId, ingredient.id(), ingredient.name(), ingredient.weightKg());
    }

    private static CreateIngredientResponseDTO toCreatedIngredient(Ingredient ingredient) {
        return new CreateIngredientResponseDTO(ingredient.id(), ingredient.name(), ingredient.weightKg());
    }
}
