package devos.food_menu.menu.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_menu")
public class MenuEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "menu_id")
    private UUID menuId;

    @Column(name = "menu_title", nullable = false, length = 50)
    private String menuTitle;

    @Column(name = "menu_description", nullable = false, length = 50)
    private String menuDescription;

    @Column(name = "menu_created_at", nullable = false)
    private LocalDateTime menuCreatedAt;

    @ManyToMany
    @JoinTable(name = "tbl_menu_food_type", joinColumns = @JoinColumn(name = "menu_id"), inverseJoinColumns = @JoinColumn(name = "food_type_id"))
    private Set<FoodTypeEntity> foodTypes;
}
