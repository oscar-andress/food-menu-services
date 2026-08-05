package devos.food_menu.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_food")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "food_id")
    private UUID foodId;

    @Column(name = "food_name", nullable = false, length = 100)
    private String foodName;

    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "food_type_id", nullable = false)
    // private FoodType foodType;
    @Column(name = "food_type_id", nullable = false)
    private UUID foodTypeId;

    @Column(name = "food_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal foodPrice;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToMany
    @JoinTable(
        name = "tbl_food_ingredient", 
        joinColumns = @JoinColumn(name ="food_id"), 
        inverseJoinColumns = @JoinColumn(name = "ingredient_id"))
    private Set<Ingredient> ingredients = new HashSet<>();
}
