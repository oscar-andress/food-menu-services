package devos.food_menu.orders.domain.exception;

import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

public class UnknownFoodException extends RuntimeException {

    public UnknownFoodException(Set<UUID> foodIds) {
        super("Unknown foods: " + new TreeSet<>(foodIds));
    }
}
