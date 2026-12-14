package devos.food_menu.menu.infrastructure.adapter.out.persistence;

import java.util.UUID;

import org.springframework.stereotype.Repository;

import devos.food_menu.menu.application.port.out.FoodTypeRepositoryPort;
import devos.food_menu.menu.infrastructure.adapter.out.persistence.repository.FoodTypeJpaRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class FoodTypeRepositoryAdapter implements FoodTypeRepositoryPort {

    private final FoodTypeJpaRepository foodTypeJpaRepository;

    @Override
    public boolean existsById(UUID foodTypeId) {
        return foodTypeJpaRepository.existsById(foodTypeId);
    }
}
