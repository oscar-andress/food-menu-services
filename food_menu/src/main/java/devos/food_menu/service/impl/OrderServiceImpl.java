package devos.food_menu.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devos.food_menu.dto.request.OrderRequestDTO;
import devos.food_menu.dto.request.UpdateOrderStatusRequestDTO;
import devos.food_menu.dto.response.OrderResponseDTO;
import devos.food_menu.shared.infrastructure.web.PageResponseDTO;
import devos.food_menu.dto.response.UpdateOrderStatusResponseDTO;
import devos.food_menu.entity.Order;
import devos.food_menu.entity.OrderDetail;
import devos.food_menu.enums.OrderStatus;
import devos.food_menu.exception.order.OrderNotFoundException;
import devos.food_menu.mapper.OrderDetailMapper;
import devos.food_menu.mapper.OrderMapper;
import devos.food_menu.repository.OrderDetailRepository;
import devos.food_menu.repository.OrderRepository;
import devos.food_menu.service.OrderService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @PersistenceContext
    private final EntityManager entityManager;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        Order order = OrderMapper.toOrder(request);
        Order savedOrder = orderRepository.saveAndFlush(order);
        entityManager.refresh(savedOrder);
        List<OrderDetail> orderDetails = request.orderDetails().stream()
                .map(orderDetail -> OrderDetailMapper.toOrderDetail(orderDetail, savedOrder.getOrderId()))
                .toList();
        orderDetailRepository.saveAll(orderDetails);
        return OrderMapper.toOrderResponseDTO(savedOrder, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrder(UUID orderId) {
        return orderRepository.findByIdWithDetailsAndFood(orderId)
                .map(order -> OrderMapper.toOrderResponseDTO(order,
                        order.getOrderDetails()
                                .stream()
                                .map(OrderDetailMapper::toOrderDetailResponseDTO)
                                .toList()))
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<OrderResponseDTO> getOrdersInDateRange(LocalDate initialDate,
                LocalDate endDate, int pageNumber, int pageSize, List<OrderStatus> status) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Order> orders = new PageImpl<>(List.of());
        
        if(status.size() == 1 && status.get(0).equals(OrderStatus.ALL)){
                orders = orderRepository.findByOrderDateBetweenOrderByOrderDateAsc(initialDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay(), pageable);
        }else{
                orders = orderRepository.findByOrderDateBetweenAndStatusInOrderByOrderDateAsc(initialDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay(), status.stream().map(st -> st.name()).toList(), pageable);
        }

        List<OrderResponseDTO> orderResponses = orders.getContent().stream()
                .map(order -> OrderMapper.toOrderResponseDTO(order,
                        order.getOrderDetails()
                                .stream()
                                .map(OrderDetailMapper::toOrderDetailResponseDTO)
                                .toList()))
                .toList();
        return new PageResponseDTO<>(orderResponses, orders.getNumber(), orders.getSize(), orders.getTotalElements(),
                orders.getTotalPages());
    }

    @Override
    @Transactional
    public UpdateOrderStatusResponseDTO updateOrderStatus(UpdateOrderStatusRequestDTO updateOrderStatus) {
        Order order = orderRepository.findById(updateOrderStatus.orderId())
            .orElseThrow( () -> new OrderNotFoundException("Order with Id " + updateOrderStatus.orderId() + "not found"));

        order.setStatus(updateOrderStatus.orderStatus().name());
        Order savedOrder = orderRepository.save(order);

        return OrderMapper.toUpdateOrderResponseDTO(savedOrder);
    }

}
