package devos.food_menu.menu.domain.model;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record Menu(UUID id, String title, String description, LocalDateTime createdAt, Set<FoodType> foodTypes) {

    public Menu {
        foodTypes = Set.copyOf(foodTypes);
    }
}
