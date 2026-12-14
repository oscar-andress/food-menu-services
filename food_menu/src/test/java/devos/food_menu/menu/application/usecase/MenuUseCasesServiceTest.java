package devos.food_menu.menu.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import devos.food_menu.menu.application.port.out.MenuRepositoryPort;
import devos.food_menu.menu.domain.exception.MenuNotFoundException;
import devos.food_menu.menu.domain.model.FoodType;
import devos.food_menu.menu.domain.model.Menu;

class MenuUseCasesServiceTest {

    private static final UUID MENU_ID = UUID.randomUUID();

    private final MenuRepositoryPort menuRepository = mock();
    private final MenuUseCasesService service = new MenuUseCasesService(menuRepository);

    @Test
    void returnsTheStoredMenu() {
        Menu menu = new Menu(MENU_ID, "Carta", "Comida casera", LocalDateTime.of(2026, 1, 2, 10, 30),
                Set.of(new FoodType(UUID.randomUUID(), "Sopas")));
        when(menuRepository.findById(MENU_ID)).thenReturn(Optional.of(menu));

        assertThat(service.getMenu(MENU_ID)).isEqualTo(menu);
    }

    @Test
    void failsWhenTheMenuDoesNotExist() {
        when(menuRepository.findById(MENU_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMenu(MENU_ID))
                .isInstanceOf(MenuNotFoundException.class)
                .hasMessage("Menu not found with id: " + MENU_ID);
    }
}
