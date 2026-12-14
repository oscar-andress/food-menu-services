package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record OrderRequestDTO(
        BigDecimal orderTotal,
        BigDecimal orderSubtotal,
        BigDecimal orderTax,
        @NotNull(message = "The order details are required")
        List<@NotNull(message = "An order detail cannot be null") @Valid OrderDetailRequestDTO> orderDetails) {
}
