package devos.food_menu.menu.application.usecase;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devos.food_menu.menu.application.port.in.CreateFoodCommand;
import devos.food_menu.menu.application.port.in.FoodUseCases;
import devos.food_menu.menu.application.port.out.FoodRepositoryPort;
import devos.food_menu.menu.application.port.out.IngredientRepositoryPort;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.shared.application.PageResult;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FoodUseCasesService implements FoodUseCases {

    private final FoodRepositoryPort foodRepository;
    private final IngredientRepositoryPort ingredientRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Food> listFoods(UUID foodTypeId, int page, int size) {
        return foodRepository.findByFoodType(foodTypeId, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Food> findFoods(Set<UUID> foodIds) {
        return foodRepository.findByIds(foodIds);
    }

    @Override
    @Transactional
    public Food createFood(CreateFoodCommand command) {
        List<Ingredient> ingredients = ingredientRepository.findByIds(command.ingredientIds());
        Food food = Food.createNew(command.name(), command.price(), command.foodTypeId(), command.active(),
                ingredients);

        return foodRepository.save(food);
    }
}
