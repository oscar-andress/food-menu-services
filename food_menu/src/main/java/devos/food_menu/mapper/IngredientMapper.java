package devos.food_menu.mapper;

import devos.food_menu.dto.response.CreateIngredientResponseDTO;
import devos.food_menu.dto.response.IngredientProjectionResponseDTO;
import devos.food_menu.entity.Ingredient;
import devos.food_menu.projection.IngredientProjection;

public class IngredientMapper {
    public static IngredientProjectionResponseDTO toIngredientResponseDTO(IngredientProjection ingredient) {
        return new IngredientProjectionResponseDTO(
                ingredient.getFoodId(),
                ingredient.getIngredientId(),
                ingredient.getIngredientName(),
                ingredient.getIngredientWeightKg());
    }

    public static CreateIngredientResponseDTO toCreateIngredientResponseDTO(Ingredient ingredient) {
        return new CreateIngredientResponseDTO(
                ingredient.getIngredientId(),
                ingredient.getIngredientName(),
                ingredient.getIngredientWeightKg());
    }
}
