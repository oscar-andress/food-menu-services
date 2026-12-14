package devos.food_menu.menu.domain.exception;

import java.util.UUID;

public class MenuNotFoundException extends RuntimeException {

    public MenuNotFoundException(UUID menuId) {
        super("Menu not found with id: " + menuId);
    }
}
