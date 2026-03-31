package com.campusmart.campus_mart.controller;

import com.campusmart.campus_mart.dto.CartItemResponse;
import com.campusmart.campus_mart.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItemResponse>> getCartItems(@PathVariable Long userId) {
        List<CartItemResponse> items = cartService.getCartItems(userId);
        return ResponseEntity.ok(items);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<CartItemResponse> addToCart(
            @PathVariable Long userId,
            @RequestBody Map<String, Long> request) {
        Long listingId = request.get("listingId");
        CartItemResponse item = cartService.addToCart(userId, listingId);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<?> updateCartItem(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> request) {
        Long listingId = Long.valueOf(request.get("listingId").toString());
        int quantity = Integer.parseInt(request.get("quantity").toString());
        
        CartItemResponse item = cartService.updateCartItemQuantity(userId, listingId, quantity);
        if (item == null) {
            return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
        }
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/{userId}/{listingId}")
    public ResponseEntity<?> removeFromCart(
            @PathVariable Long userId,
            @PathVariable Long listingId) {
        cartService.removeFromCart(userId, listingId);
        return ResponseEntity.ok(Map.of("message", "Item removed from cart"));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }

    @GetMapping("/{userId}/count")
    public ResponseEntity<Map<String, Long>> getCartCount(@PathVariable Long userId) {
        long count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }
}
