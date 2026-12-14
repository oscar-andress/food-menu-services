package devos.food_menu.orders.infrastructure.adapter.in.web.dto.request;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequestDTO(
        BigDecimal orderTotal,
        BigDecimal orderSubtotal,
        BigDecimal orderTax,
        List<OrderDetailRequestDTO> orderDetails) {
}
