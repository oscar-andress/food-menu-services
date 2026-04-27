package devos.food_menu.mapper;

import devos.food_menu.dto.response.FoodTypeResponseDTO;
import devos.food_menu.entity.FoodType;

public class FoodTypeMapper {
    public static FoodTypeResponseDTO toFoodTypeResponseDTO(FoodType foodType) {
        return new FoodTypeResponseDTO(
                foodType.getFoodTypeId(),
                foodType.getFoodTypeName());
    }
}
