package devos.food_menu.service.impl;

import devos.food_menu.dto.response.FoodTypeResponseDTO;
import devos.food_menu.dto.response.MenuResponseDTO;
import devos.food_menu.entity.Menu;
import devos.food_menu.exception.menu.MenuNotFoundException;
import devos.food_menu.mapper.FoodTypeMapper;
import devos.food_menu.mapper.MenuMapper;
import devos.food_menu.repository.MenuRepository;
import devos.food_menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;

    @Override
    @Transactional(readOnly = true)
    public MenuResponseDTO getMenuWithFoodTypes(UUID menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new MenuNotFoundException("Menu not found with id: " + menuId));

        Set<FoodTypeResponseDTO> foodTypeResponseDTOs = menu.getFoodTypes().stream()
                .map(FoodTypeMapper::toFoodTypeResponseDTO)
                .collect(Collectors.toSet());

        return MenuMapper.toMenuResponseDTO(menu, foodTypeResponseDTOs);
    }
}
