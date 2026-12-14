package devos.food_menu.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import devos.food_menu.dto.request.OrderRequestDTO;
import devos.food_menu.dto.request.UpdateOrderStatusRequestDTO;
import devos.food_menu.dto.response.OrderResponseDTO;
import devos.food_menu.shared.infrastructure.web.PageResponseDTO;
import devos.food_menu.dto.response.UpdateOrderStatusResponseDTO;
import devos.food_menu.enums.OrderStatus;

public interface OrderService {
    OrderResponseDTO createOrder(OrderRequestDTO order);
    OrderResponseDTO getOrder(UUID orderId);
    PageResponseDTO<OrderResponseDTO> getOrdersInDateRange(LocalDate initialDate, 
                                                           LocalDate endDate, 
                                                           int pageNumber,
                                                           int pageSize, 
                                                           List<OrderStatus> status);
    UpdateOrderStatusResponseDTO updateOrderStatus(UpdateOrderStatusRequestDTO updateOrderStatus);
}
