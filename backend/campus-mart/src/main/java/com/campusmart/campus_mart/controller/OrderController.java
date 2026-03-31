package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.OrderResponse;
import com.campusmart.campus_mart.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<OrderResponse>> getBuyerOrders(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getBuyerOrders(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{userId}/seller")
    public ResponseEntity<List<OrderResponse>> getSellerOrders(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getSellerOrders(userId);
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<OrderResponse> placeOrder(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> orderData) {
        OrderResponse order = orderService.placeOrder(userId, orderData);
        return ResponseEntity.ok(order);
    }
}
