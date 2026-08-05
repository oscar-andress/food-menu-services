package devos.food_menu.service.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devos.food_menu.dto.request.CreateFoodRequestDTO;
import devos.food_menu.dto.response.CreateFoodResposeDTO;
import devos.food_menu.dto.response.CreateIngredientResponseDTO;
import devos.food_menu.dto.response.FoodResponseDTO;
import devos.food_menu.dto.response.IngredientProjectionResponseDTO;
import devos.food_menu.dto.response.PageResponseDTO;
import devos.food_menu.entity.Food;
import devos.food_menu.entity.Ingredient;
import devos.food_menu.mapper.FoodMapper;
import devos.food_menu.mapper.IngredientMapper;
import devos.food_menu.repository.FoodRepository;
import devos.food_menu.repository.IngredientRepository;
import devos.food_menu.service.FoodService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodServiceImpl implements FoodService {

    private final FoodRepository foodRepository;
    private final IngredientRepository ingredientRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<FoodResponseDTO> getFoods(UUID foodTypeId, int pageNumber, int pageSize) {
        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);

        Page<Food> pageFood = foodRepository.findByFoodTypeId(foodTypeId, pageRequest);
        List<UUID> foodIds = pageFood.getContent().stream().map(Food::getFoodId).toList();
        Map<UUID, List<IngredientProjectionResponseDTO>> ingredientsMap = ingredientRepository
                        .findByFoodIds(foodIds)
                        .stream()
                        .map(IngredientMapper::toIngredientResponseDTO)
                        .collect(Collectors.groupingBy(IngredientProjectionResponseDTO::foodId));
        List<FoodResponseDTO> result = pageFood.getContent()
                        .stream()
                        .map(food -> FoodMapper.toFoodResponseDTO(
                                        food,
                                        ingredientsMap.get(food.getFoodId())))
                        .toList();
        return new PageResponseDTO<FoodResponseDTO>(result, pageFood.getNumber(), pageFood.getSize(),
                        pageFood.getTotalElements(),
                        pageFood.getTotalPages());
    }

    @Override
    @Transactional
    public CreateFoodResposeDTO createFood(CreateFoodRequestDTO request) {
        Food food = FoodMapper.toFoodEntity(request);
        List<Ingredient> ingredients = ingredientRepository.findByIngredientIdIn(request.ingredientIds().stream().toList());
        food.getIngredients().addAll(ingredients);
        Food savedFood = foodRepository.save(food);
        List<CreateIngredientResponseDTO> ingredientDTOs =  savedFood.getIngredients()
            .stream()
            .map(IngredientMapper :: toCreateIngredientResponseDTO)
            .toList();
        return FoodMapper.toCreateFoodResponseDTO(savedFood, ingredientDTOs);
    }

}
