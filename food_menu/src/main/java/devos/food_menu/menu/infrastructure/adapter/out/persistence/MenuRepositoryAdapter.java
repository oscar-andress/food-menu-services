package devos.food_menu.menu.infrastructure.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import devos.food_menu.menu.application.port.out.MenuRepositoryPort;
import devos.food_menu.menu.domain.model.Menu;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.mapper.MenuPersistenceMapper;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.repository.MenuJpaRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class MenuRepositoryAdapter implements MenuRepositoryPort {

    private final MenuJpaRepository menuJpaRepository;

    @Override
    public Optional<Menu> findById(UUID menuId) {
        return menuJpaRepository.findById(menuId).map(MenuPersistenceMapper::toDomain);
    }
}
