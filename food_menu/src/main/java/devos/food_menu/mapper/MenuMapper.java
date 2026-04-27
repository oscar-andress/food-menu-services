package devos.food_menu.mapper;

import java.util.Set;

import devos.food_menu.dto.response.FoodTypeResponseDTO;
import devos.food_menu.dto.response.MenuResponseDTO;
import devos.food_menu.entity.Menu;

public class MenuMapper {
    public static MenuResponseDTO toMenuResponseDTO(Menu menu, Set<FoodTypeResponseDTO> foodTypes) {
        return new MenuResponseDTO(
                menu.getMenuId(),
                menu.getMenuTitle(),
                menu.getMenuDescription(),
                menu.getMenuCreatedAt(),
                foodTypes);
    }
}
