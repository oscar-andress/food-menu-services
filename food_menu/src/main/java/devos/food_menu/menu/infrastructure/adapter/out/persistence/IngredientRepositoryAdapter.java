package devos.food_menu.menu.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import devos.food_menu.menu.application.port.out.IngredientRepositoryPort;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.mapper.MenuPersistenceMapper;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.repository.IngredientJpaRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class IngredientRepositoryAdapter implements IngredientRepositoryPort {

    private final IngredientJpaRepository ingredientJpaRepository;

    @Override
    public List<Ingredient> findByIds(Set<UUID> ingredientIds) {
        return ingredientJpaRepository.findAllById(ingredientIds).stream()
                .map(MenuPersistenceMapper::toDomain)
                .toList();
    }
}
