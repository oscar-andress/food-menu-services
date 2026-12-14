package devos.food_menu.menu.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import devos.food_menu.menu.application.port.out.FoodRepositoryPort;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.FoodEntity;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.mapper.MenuPersistenceMapper;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.repository.FoodJpaRepository;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.repository.IngredientJpaRepository;
import devos.food_menu.shared.application.PageResult;
import devos.food_menu.shared.infrastructure.persistence.PageResults;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class FoodRepositoryAdapter implements FoodRepositoryPort {

    private final FoodJpaRepository foodJpaRepository;
    private final IngredientJpaRepository ingredientJpaRepository;

    /** Ingredients load lazily in batches (hibernate.default_batch_fetch_size), not one query per food. */
    @Override
    public PageResult<Food> findByFoodType(UUID foodTypeId, int page, int size) {
        return PageResults.from(foodJpaRepository.findByFoodTypeId(foodTypeId, PageRequest.of(page, size))
                .map(MenuPersistenceMapper::toDomain));
    }

    @Override
    public List<Food> findByIds(Set<UUID> foodIds) {
        return foodJpaRepository.findAllById(foodIds).stream().map(MenuPersistenceMapper::toDomain).toList();
    }

    @Override
    public Food save(Food food) {
        return MenuPersistenceMapper.toDomain(foodJpaRepository.save(toNewEntity(food)));
    }

    private FoodEntity toNewEntity(Food food) {
        FoodEntity entity = new FoodEntity();
        entity.setFoodName(food.name());
        entity.setFoodPrice(food.price());
        entity.setFoodTypeId(food.foodTypeId());
        entity.setActive(food.active());
        food.ingredients().stream()
                .map(Ingredient::id)
                .map(ingredientJpaRepository::getReferenceById)
                .forEach(entity.getIngredients()::add);
        return entity;
    }
}
