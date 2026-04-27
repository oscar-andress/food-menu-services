package devos.food_menu.exception.menu;

public class MenuNotFoundException extends MenuException {

    public MenuNotFoundException(String message) {
        super(message, "MENU_NOT_FOUND");
    }

}
