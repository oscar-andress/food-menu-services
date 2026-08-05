package devos.food_menu.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import devos.food_menu.entity.Ingredient;
import devos.food_menu.projection.IngredientProjection;

public interface IngredientRepository extends JpaRepository<Ingredient, UUID> {
    @Query(value = """
            SELECT
                fi.food_id as foodId,
                i.ingredient_id as ingredientId,
                i.ingredient_name as ingredientName,
                i.ingredient_weight_kg as ingredientWeightKg
            FROM tbl_food_ingredient fi
            INNER JOIN tbl_ingredient i ON i.ingredient_id = fi.ingredient_id
            WHERE fi.food_id IN (:foodIds)
            """, nativeQuery = true)
    List<IngredientProjection> findByFoodIds(@Param("foodIds") List<UUID> foodIds);

    List<Ingredient> findByIngredientIdIn(List<UUID> ingredientIds);
}
