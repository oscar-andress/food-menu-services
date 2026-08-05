package devos.food_menu.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import devos.food_menu.entity.Food;
import devos.food_menu.projection.FoodProjection;

public interface FoodRepository extends JpaRepository<Food, UUID> {
    Page<Food> findByFoodTypeId(UUID foodTypeId, Pageable pageable);

    @Query(value = """
            SELECT f.food_id as foodId,
            f.food_name as foodName,
            f.food_price as foodPrice,
            i.ingredient_id as ingredientId,
            d.ingredient_name as ingredientName,
            d.ingredient_weight_kg as ingredientWeightKg
            FROM tbl_food f
            INNER JOIN tbl_food_ingredient i ON i.food_id = f.food_id
            INNER JOIN tbl_ingredient d ON d.ingredient_id = i.ingredient_id
            WHERE f.food_type_id = :foodTypeId
            """, countQuery = """
            SELECT COUNT(*)
            FROM tbl_food f
            INNER JOIN tbl_food_ingredient i ON i.food_id = f.food_id
            INNER JOIN tbl_ingredient d ON d.ingredient_id = i.ingredient_id
            WHERE f.food_type_id = :foodTypeId
            """, nativeQuery = true)
    Page<FoodProjection> queryFindByFoodTypeId(UUID foodTypeId, Pageable pageable);
}
