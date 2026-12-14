package devos.food_menu.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import devos.food_menu.dto.request.UpdateOrderStatusRequestDTO;
import devos.food_menu.dto.request.OrderRequestDTO;
import devos.food_menu.dto.response.OrderResponseDTO;
import devos.food_menu.shared.infrastructure.web.PageResponseDTO;
import devos.food_menu.dto.response.UpdateOrderStatusResponseDTO;
import devos.food_menu.enums.OrderStatus;
import devos.food_menu.service.OrderService;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/menus")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderResponseDTO> createOrder(@RequestBody OrderRequestDTO order) {
        return new ResponseEntity<>(orderService.createOrder(order), HttpStatus.CREATED);
    }

    @GetMapping("/orders/detail/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderService.getOrder(orderId));
    }

    @GetMapping("/orders/{initialDate}/{endDate}/{pageNumber}/{pageSize}/{status}")
    public ResponseEntity<PageResponseDTO<OrderResponseDTO>> getOrdersInDateRange(
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate initialDate,
            @PathVariable @DateTimeFormat(pattern = "dd-MM-yyyy") LocalDate endDate,
            @PathVariable int pageNumber, @PathVariable int pageSize, 
            @PathVariable List<OrderStatus> status) {
        return ResponseEntity.ok(orderService.getOrdersInDateRange(initialDate, endDate, pageNumber, pageSize, status));
    }

    @PutMapping("/orders/status")
    public ResponseEntity<UpdateOrderStatusResponseDTO> updateOrderStatus(@RequestBody UpdateOrderStatusRequestDTO request) {
        return new ResponseEntity<>(orderService.updateOrderStatus(request), HttpStatus.OK);
    }

}
