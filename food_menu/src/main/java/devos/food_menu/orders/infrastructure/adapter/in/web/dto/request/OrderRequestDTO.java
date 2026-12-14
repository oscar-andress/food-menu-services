package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** The amounts that clients also send are ignored: the backend calculates them. */
public record OrderRequestDTO(
        @NotNull(message = "The order details are required")
        List<@NotNull(message = "An order detail cannot be null") @Valid OrderDetailRequestDTO> orderDetails) {
}
