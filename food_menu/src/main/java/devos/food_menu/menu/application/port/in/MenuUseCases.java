package devos.food_menu.menu.application.port.in;

import java.util.UUID;

import devos.food_menu.menu.domain.model.Menu;

public interface MenuUseCases {

    Menu getMenu(UUID menuId);
}
