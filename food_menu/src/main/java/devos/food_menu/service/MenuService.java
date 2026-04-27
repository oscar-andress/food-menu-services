package devos.food_menu.service;

import java.util.UUID;

import devos.food_menu.dto.response.MenuResponseDTO;

public interface MenuService {
        MenuResponseDTO getMenuWithFoodTypes(UUID menuId);
}
