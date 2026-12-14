package devos.food_menu.menu.application.port.out;

import java.util.UUID;

public interface FoodTypeRepositoryPort {

    boolean existsById(UUID foodTypeId);
}
