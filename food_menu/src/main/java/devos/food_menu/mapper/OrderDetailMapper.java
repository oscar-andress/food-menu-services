package devos.food_menu.mapper;

import java.util.UUID;

import devos.food_menu.dto.request.OrderDetailRequestDTO;
import devos.food_menu.dto.response.OrderDetailResponseDTO;
import devos.food_menu.entity.Food;
import devos.food_menu.entity.OrderDetail;

public class OrderDetailMapper {
    public static OrderDetail toOrderDetail(OrderDetailRequestDTO request, UUID orderId) {
        OrderDetail orderDetail = new OrderDetail();
        orderDetail.setOrderId(orderId);
        Food foodReference = new Food();
        foodReference.setFoodId(request.foodId());
        orderDetail.setFood(foodReference);
        orderDetail.setQuantity(request.quantity());
        orderDetail.setPrice(request.price());
        return orderDetail;
    }

    public static OrderDetailResponseDTO toOrderDetailResponseDTO(OrderDetail orderDetail) {
        return new OrderDetailResponseDTO(
                orderDetail.getOrderDetailId(),
                orderDetail.getOrderId(),
                orderDetail.getFood().getFoodId(),
                orderDetail.getQuantity(),
                orderDetail.getPrice(),
                orderDetail.getFood().getFoodName());
    }
}
