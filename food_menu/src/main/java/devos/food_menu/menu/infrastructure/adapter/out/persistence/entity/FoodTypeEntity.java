package devos.food_menu.menu.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_food_type")
public class FoodTypeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "food_type_id")
    private UUID foodTypeId;

    @Column(name = "food_type_name", nullable = false, length = 60)
    private String foodTypeName;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
