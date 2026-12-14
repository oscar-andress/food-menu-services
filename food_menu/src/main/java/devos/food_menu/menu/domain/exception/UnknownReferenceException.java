package devos.food_menu.menu.domain.exception;

import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/** A food refers to a food type or to ingredients that do not exist. */
public class UnknownReferenceException extends RuntimeException {

    private UnknownReferenceException(String message) {
        super(message);
    }

    public static UnknownReferenceException foodType(UUID foodTypeId) {
        return new UnknownReferenceException("Unknown food type: " + foodTypeId);
    }

    public static UnknownReferenceException ingredients(Set<UUID> ingredientIds) {
        return new UnknownReferenceException("Unknown ingredients: " + new TreeSet<>(ingredientIds));
    }
}
