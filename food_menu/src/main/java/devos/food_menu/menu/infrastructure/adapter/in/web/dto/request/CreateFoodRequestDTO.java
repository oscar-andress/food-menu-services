package devos.food_menu.menu.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateFoodRequestDTO(
        @NotBlank(message = "The food name cannot be empty or blank")
        @Size(max = 100, message = "The food name cannot exceed 100 characters")
        String foodName,
        @NotNull(message = "The food price is required")
        @Positive(message = "The food price must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "The food price allows 8 digits and 2 decimals")
        BigDecimal foodPrice,
        @NotNull(message = "The food type ID is required")
        UUID foodTypeId,
        @NotNull(message = "The active status is required")
        Boolean active,
        @NotEmpty(message = "A food must have at least one ingredient")
        Set<@NotNull(message = "An ingredient ID cannot be null") UUID> ingredientIds) {
}
