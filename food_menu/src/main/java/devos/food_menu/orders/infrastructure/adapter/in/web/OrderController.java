package devos.food_menu.orders.infrastructure.adapter.in.web;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import devos.food_menu.orders.application.port.in.OrderSearch;
import devos.food_menu.orders.application.port.in.OrderUseCases;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.request.OrderRequestDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.request.OrderStatusFilter;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.request.UpdateOrderStatusRequestDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.response.OrderResponseDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.dto.response.UpdateOrderStatusResponseDTO;
import devos.food_menu.orders.infrastructure.adapter.in.web.mapper.OrderWebMapper;
import devos.food_menu.shared.infrastructure.web.PageResponseDTO;
import devos.food_menu.shared.infrastructure.web.Pagination;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/menus/orders")
@CrossOrigin
public class OrderController {

    private static final String DATE_PATTERN = "dd-MM-yyyy";

    private final OrderUseCases orderUseCases;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrder(@RequestBody @Valid OrderRequestDTO request) {
        return OrderWebMapper.toCreatedResponse(orderUseCases.placeOrder(OrderWebMapper.toCommand(request)));
    }

    @GetMapping("/detail/{orderId}")
    public OrderResponseDTO getOrder(@PathVariable UUID orderId) {
        return OrderWebMapper.toResponse(orderUseCases.getOrder(orderId));
    }

    @GetMapping("/{initialDate}/{endDate}/{pageNumber}/{pageSize}/{status}")
    public PageResponseDTO<OrderResponseDTO> getOrdersInDateRange(
            @PathVariable @DateTimeFormat(pattern = DATE_PATTERN) LocalDate initialDate,
            @PathVariable @DateTimeFormat(pattern = DATE_PATTERN) LocalDate endDate,
            @PathVariable @Min(0) int pageNumber,
            @PathVariable @Min(1) @Max(Pagination.MAX_PAGE_SIZE) int pageSize,
            @PathVariable List<OrderStatusFilter> status) {
        OrderSearch search = new OrderSearch(initialDate, endDate, OrderStatusFilter.toStatuses(status),
                pageNumber, pageSize);
        return PageResponseDTO.from(orderUseCases.searchOrders(search), OrderWebMapper::toResponse);
    }

    @PutMapping("/status")
    public UpdateOrderStatusResponseDTO updateOrderStatus(@RequestBody @Valid UpdateOrderStatusRequestDTO request) {
        return OrderWebMapper.toStatusResponse(
                orderUseCases.changeStatus(request.orderId(), request.orderStatus()));
    }
}
