package devos.food_menu.menu.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import devos.food_menu.menu.application.port.in.CreateFoodCommand;
import devos.food_menu.menu.application.port.out.FoodRepositoryPort;
import devos.food_menu.menu.application.port.out.FoodTypeRepositoryPort;
import devos.food_menu.menu.application.port.out.IngredientRepositoryPort;
import devos.food_menu.menu.domain.exception.UnknownReferenceException;
import devos.food_menu.menu.domain.model.Food;
import devos.food_menu.menu.domain.model.Ingredient;
import devos.food_menu.shared.application.PageResult;

class FoodUseCasesServiceTest {

    private static final UUID SOUPS_ID = UUID.randomUUID();
    private static final BigDecimal PRICE = new BigDecimal("4.50");
    private static final Ingredient POTATO = new Ingredient(UUID.randomUUID(), "Papa", new BigDecimal("0.30"));

    private final FoodRepositoryPort foodRepository = mock();
    private final FoodTypeRepositoryPort foodTypeRepository = mock();
    private final IngredientRepositoryPort ingredientRepository = mock();
    private final FoodUseCasesService service = new FoodUseCasesService(foodRepository, foodTypeRepository,
            ingredientRepository);

    @Test
    void listsTheRequestedPageOfFoods() {
        Food locro = new Food(UUID.randomUUID(), "Locro", PRICE, SOUPS_ID, true, List.of(POTATO));
        PageResult<Food> page = new PageResult<>(List.of(locro), 2, 6, 13, 3);
        when(foodRepository.findByFoodType(SOUPS_ID, 2, 6)).thenReturn(page);

        assertThat(service.listFoods(SOUPS_ID, 2, 6)).isEqualTo(page);
    }

    @Test
    void findsFoodsByTheirIds() {
        Food locro = new Food(UUID.randomUUID(), "Locro", PRICE, SOUPS_ID, true, List.of(POTATO));
        when(foodRepository.findByIds(Set.of(locro.id()))).thenReturn(List.of(locro));

        assertThat(service.findFoods(Set.of(locro.id()))).containsExactly(locro);
    }

    @Test
    void createsAFoodWithItsResolvedIngredients() {
        Food unsaved = new Food(null, "Locro", PRICE, SOUPS_ID, true, List.of(POTATO));
        Food saved = new Food(UUID.randomUUID(), "Locro", PRICE, SOUPS_ID, true, List.of(POTATO));
        when(foodTypeRepository.existsById(SOUPS_ID)).thenReturn(true);
        when(ingredientRepository.findByIds(Set.of(POTATO.id()))).thenReturn(List.of(POTATO));
        when(foodRepository.save(unsaved)).thenReturn(saved);

        Food created = service.createFood(
                new CreateFoodCommand("Locro", PRICE, SOUPS_ID, true, Set.of(POTATO.id())));

        assertThat(created).isEqualTo(saved);
    }

    @Test
    void rejectsAnUnknownFoodType() {
        when(foodTypeRepository.existsById(SOUPS_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.createFood(
                new CreateFoodCommand("Locro", PRICE, SOUPS_ID, true, Set.of(POTATO.id()))))
                .isInstanceOf(UnknownReferenceException.class)
                .hasMessage("Unknown food type: " + SOUPS_ID);
        verify(foodRepository, never()).save(any());
    }

    @Test
    void rejectsUnknownIngredientsAndNamesOnlyThose() {
        UUID unknownId = UUID.randomUUID();
        Set<UUID> requested = Set.of(POTATO.id(), unknownId);
        when(foodTypeRepository.existsById(SOUPS_ID)).thenReturn(true);
        when(ingredientRepository.findByIds(requested)).thenReturn(List.of(POTATO));

        assertThatThrownBy(() -> service.createFood(
                new CreateFoodCommand("Locro", PRICE, SOUPS_ID, true, requested)))
                .isInstanceOf(UnknownReferenceException.class)
                .hasMessage("Unknown ingredients: [" + unknownId + "]");
        verify(foodRepository, never()).save(any());
    }
}
