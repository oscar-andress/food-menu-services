package devos.food_menu.menu.infrastructure.adapter.out.persistence.mapper;

import java.util.stream.Collectors;

import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.domain.model.FoodType;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.menu.domain.model.Menu;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.FoodEntity;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.FoodTypeEntity;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.IngredientEntity;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.entity.MenuEntity;

public final class MenuPersistenceMapper {

    private MenuPersistenceMapper() {
    }

    public static Menu toDomain(MenuEntity entity) {
        return new Menu(entity.getMenuId(), entity.getMenuTitle(), entity.getMenuDescription(),
                entity.getMenuCreatedAt(),
                entity.getFoodTypes().stream().map(MenuPersistenceMapper::toDomain).collect(Collectors.toSet()));
    }

    public static Food toDomain(FoodEntity entity) {
        return new Food(entity.getFoodId(), entity.getFoodName(), entity.getFoodPrice(), entity.getFoodTypeId(),
                entity.isActive(), entity.getIngredients().stream().map(MenuPersistenceMapper::toDomain).toList());
    }

    public static Ingredient toDomain(IngredientEntity entity) {
        return new Ingredient(entity.getIngredientId(), entity.getIngredientName(), entity.getIngredientWeightKg());
    }

    private static FoodType toDomain(FoodTypeEntity entity) {
        return new FoodType(entity.getFoodTypeId(), entity.getFoodTypeName());
    }
}
