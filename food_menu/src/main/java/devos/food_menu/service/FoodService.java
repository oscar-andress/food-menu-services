package devos.food_menu.service;

import java.util.UUID;

import devos.food_menu.dto.request.CreateFoodRequestDTO;
import devos.food_menu.dto.response.CreateFoodResposeDTO;
import devos.food_menu.dto.response.FoodResponseDTO;
import devos.food_menu.dto.response.PageResponseDTO;

public interface FoodService {
    PageResponseDTO<FoodResponseDTO> getFoods(UUID foodTypeId, int pageNumber, int pageSize);
    CreateFoodResposeDTO createFood(CreateFoodRequestDTO request);

}
