package devos.food_menu.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponseDTO(
        UUID orderId,
        String orderNumber,
        LocalDateTime orderDate,
        BigDecimal orderTotal,
        BigDecimal orderSubtotal,
        BigDecimal orderTax,
        String status,
        List<OrderDetailResponseDTO> orderDetails) {

}
