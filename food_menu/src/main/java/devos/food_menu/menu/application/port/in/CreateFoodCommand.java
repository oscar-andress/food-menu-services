package devos.food_menu.menu.application.port.in;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record CreateFoodCommand(String name, BigDecimal price, UUID foodTypeId, boolean active,
                                Set<UUID> ingredientIds) {
}
