package devos.food_menu.menu.infrastructure.adapter.in.web.mapper;

import java.util.stream.Collectors;

import devos.food_menu.menu.domain.model.FoodType;
import devos.food_menu.menu.domain.model.Menu;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.FoodTypeResponseDTO;
import devos.food_menu.menu.infrastructure.adapter.in.web.dto.response.MenuResponseDTO;

public final class MenuWebMapper {

    private MenuWebMapper() {
    }

    public static MenuResponseDTO toResponse(Menu menu) {
        return new MenuResponseDTO(
                menu.id(),
                menu.title(),
                menu.description(),
                menu.createdAt(),
                menu.foodTypes().stream().map(MenuWebMapper::toResponse).collect(Collectors.toSet()));
    }

    private static FoodTypeResponseDTO toResponse(FoodType foodType) {
        return new FoodTypeResponseDTO(foodType.id(), foodType.name());
    }
}
