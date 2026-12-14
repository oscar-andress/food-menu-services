package devos.food_menu.menu.application.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devos.food_menu.menu.application.port.in.MenuUseCases;
import devos.food_menu.menu.application.port.out.MenuRepositoryPort;
import devos.food_menu.menu.domain.exception.MenuNotFoundException;
import devos.food_menu.menu.domain.model.Menu;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuUseCasesService implements MenuUseCases {

    private final MenuRepositoryPort menuRepository;

    @Override
    @Transactional(readOnly = true)
    public Menu getMenu(UUID menuId) {
        return menuRepository.findById(menuId)
                .orElseThrow(() -> new MenuNotFoundException(menuId));
    }
}
