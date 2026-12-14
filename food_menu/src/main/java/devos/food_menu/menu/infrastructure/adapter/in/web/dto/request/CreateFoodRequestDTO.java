package devos.food_menu.menu.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateFoodRequestDTO(
    @NotNull(message = "The food name is required")
    @NotBlank(message = "The food name cannot be empty or blank")
    String foodName,

    @NotNull(message = "The food price is required")
    @Positive(message = "The food price must be greater than zero")
    BigDecimal foodPrice,

    @NotNull(message = "The food type ID is required")
    UUID foodTypeId,

    @NotNull(message = "The active status is required")
    Boolean active,

    @NotNull(message = "Ingredient list cannot be null")
    @NotEmpty(message = "A food must have at least one ingredient")
    Set<UUID> ingredientIds 
) {
    
}
