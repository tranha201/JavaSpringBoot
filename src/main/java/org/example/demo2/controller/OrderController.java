package org.example.demo2.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.demo2.model.dto.OrderCartSummaryDTO;
import org.example.demo2.model.dto.OrderRequestDTO;
import org.example.demo2.model.dto.OrderResponseDTO;
import org.example.demo2.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Order", description = "Quản lý Order")

public class OrderController {
    @Autowired
    private OrderService orderService;


    @PostMapping("/create")
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO requestDTO) {
        OrderResponseDTO response = orderService.createOrder(requestDTO.getShippingAddress());
        return ResponseEntity.ok(response);
    }
    // Order summary (Order + cart summary)
    // Order cancel(PENDING,CONFIRMED được phép cancel)
    // Order next step(PENDING,CONFIRMED,PROCESSING,SHIPPED,DELIVERED) Nếu có 1 bước trong 3 bước PENDING,CONFIRMED,PROCESSING failed, thì chuyển order status = FAILED
    // Order return(chỉ tro return khi status = DELIVERED)
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getOrdersByUserId(@PathVariable Integer userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @PutMapping("/user/{userId}/cancel/{orderId}")
    public ResponseEntity<?> cancelOrder(@PathVariable Integer orderId, @PathVariable String userId) throws AccessDeniedException {
        orderService.cancelOrder(orderId);
        return ResponseEntity.ok("Order cancelled successfully.");
    }

    @PutMapping("/next-step/{orderId}")
    public ResponseEntity<?> nextStepOrder(@PathVariable Integer orderId, @RequestParam(defaultValue = "false") boolean isStepFailed) {
        orderService.nextStepOrder(orderId, isStepFailed);
        return ResponseEntity.ok("Order moved to next step successfully.");
    }

    @PutMapping("/{orderId}/return")
    public ResponseEntity<String> returnOrder(@PathVariable Integer orderId) {
        orderService.returnOrder(orderId);
        return ResponseEntity.ok("Order returned successfully");
    }
}

