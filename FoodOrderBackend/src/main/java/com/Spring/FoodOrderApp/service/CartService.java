package com.Spring.FoodOrderApp.service;

import com.Spring.FoodOrderApp.dto.CartRequest;
import com.Spring.FoodOrderApp.model.CartItem;
import com.Spring.FoodOrderApp.model.Product;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.repository.CartItemRepository;
import com.Spring.FoodOrderApp.repository.ProductRepository;
import com.Spring.FoodOrderApp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public List<CartItem> getCartItems(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        return cartItemRepository.findByUser(user);
    }

    public CartItem addItem(CartRequest request) {
        UserEntity user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be at least one.");
        }
        if (product.getInventory() < request.getQuantity()) {
            throw new IllegalArgumentException("Not enough inventory available.");
        }
        CartItem item = new CartItem(user, product, request.getQuantity());
        return cartItemRepository.save(item);
    }

    public void clearCart(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        cartItemRepository.deleteByUser(user);
    }

    public void removeItem(String username, Long productId) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        List<CartItem> items = cartItemRepository.findByUserAndProductId(user, productId);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Cart item not found.");
        }
        cartItemRepository.deleteAll(items);
    }

    public void removeItemById(String username, Long cartItemId) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found."));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to user.");
        }
        cartItemRepository.delete(item);
    }
}
