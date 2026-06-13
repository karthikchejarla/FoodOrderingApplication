package com.Spring.FoodOrderApp.controller;

import com.Spring.FoodOrderApp.dto.ApiResponse;
import com.Spring.FoodOrderApp.dto.CartRequest;
import com.Spring.FoodOrderApp.model.CartItem;
import com.Spring.FoodOrderApp.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{username}")
    public List<CartItem> getCart(@PathVariable String username) {
        return cartService.getCartItems(username);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody CartRequest request) {
        try {
            CartItem item = cartService.addItem(request);
            return ResponseEntity.ok(item);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @DeleteMapping("/{username}/{productId}")
    public ResponseEntity<?> removeItem(@PathVariable String username, @PathVariable Long productId) {
        try {
            cartService.removeItem(username, productId);
            return ResponseEntity.ok(new ApiResponse(true, "Item removed from cart."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @DeleteMapping("/{username}/item/{itemId}")
    public ResponseEntity<?> removeCartItem(@PathVariable String username, @PathVariable Long itemId) {
        try {
            cartService.removeItemById(username, itemId);
            return ResponseEntity.ok(new ApiResponse(true, "Item removed from cart."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @DeleteMapping("/clear/{username}")
    public ResponseEntity<?> clearCart(@PathVariable String username) {
        try {
            cartService.clearCart(username);
            return ResponseEntity.ok(new ApiResponse(true, "Cart cleared."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
