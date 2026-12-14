package devos.food_menu.orders.infrastructure.adapter.out.menu;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import devos.food_menu.menu.application.port.in.FoodUseCases;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.orders.application.port.out.FoodCatalogPort;
import devos.food_menu.orders.domain.model.FoodSnapshot;
import lombok.RequiredArgsConstructor;

/** The only class of the orders context allowed to know the menu context. */
@Component
@RequiredArgsConstructor
public class FoodCatalogAdapter implements FoodCatalogPort {

    private final FoodUseCases foodUseCases;

    @Override
    public Map<UUID, FoodSnapshot> findByIds(Set<UUID> foodIds) {
        return foodUseCases.findFoods(foodIds).stream()
                .map(FoodCatalogAdapter::toSnapshot)
                .collect(Collectors.toMap(FoodSnapshot::id, Function.identity()));
    }

    private static FoodSnapshot toSnapshot(Food food) {
        return new FoodSnapshot(food.id(), food.name(), food.price());
    }
}
