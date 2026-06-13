package com.Spring.FoodOrderApp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Spring.FoodOrderApp.dto.ApiResponse;
import com.Spring.FoodOrderApp.dto.ApprovalRequest;
import com.Spring.FoodOrderApp.dto.PaymentRequest;
import com.Spring.FoodOrderApp.model.OrderEntity;
import com.Spring.FoodOrderApp.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(@RequestBody ApprovalRequest request) {
        try {
            OrderEntity order = orderService.placeOrder(request.getUsername());
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/{orderId}/pay")
    public ResponseEntity<?> completePayment(
            @PathVariable Long orderId,
            @RequestBody PaymentRequest request
    ) {
        try {
            if (request.getUsername() == null || request.getUsername().isBlank()) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Username is required for payment."));
            }
            OrderEntity order = orderService.completePayment(orderId, request.getUsername());
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/user/{username}")
    public List<OrderEntity> getUserOrders(@PathVariable String username) {
        return orderService.getUserOrders(username);
    }

    @PostMapping("/{orderId}/reorder")
    public ResponseEntity<?> reorder(@PathVariable Long orderId, @RequestBody ApprovalRequest request) {
        try {
            orderService.reorder(orderId, request.getUsername());
            return ResponseEntity.ok(new ApiResponse(true, "Order items added back to cart."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/owner/{username}/pending")
    public List<OrderEntity> getOwnerPendingOrders(@PathVariable String username) {
        return orderService.getOwnerPendingOrders(username);
    }

    @PostMapping("/{orderId}/respond")
    public ResponseEntity<?> respondToOrder(@PathVariable Long orderId, @RequestBody ApprovalRequest request) {
        try {
            OrderEntity order = orderService.respondToOrder(orderId, request.getApproved(), request.getUsername());
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
