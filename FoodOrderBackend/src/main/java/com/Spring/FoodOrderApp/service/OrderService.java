package com.Spring.FoodOrderApp.service;

import com.Spring.FoodOrderApp.model.*;
import com.Spring.FoodOrderApp.repository.CartItemRepository;
import com.Spring.FoodOrderApp.repository.OrderRepository;
import com.Spring.FoodOrderApp.repository.ProductRepository;
import com.Spring.FoodOrderApp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderEntity placeOrder(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty.");
        }
        String restaurantName = cartItems.get(0).getProduct().getRestaurantName();
        UserEntity owner = cartItems.get(0).getProduct().getOwner();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            if (item.getProduct().getInventory() < item.getQuantity()) {
                throw new IllegalArgumentException("One or more products do not have sufficient inventory.");
            }
            if (!item.getProduct().getRestaurantName().equalsIgnoreCase(restaurantName)) {
                throw new IllegalArgumentException("All items in the cart must come from the same restaurant.");
            }
            total = total.add(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        OrderEntity order = new OrderEntity(user, owner, restaurantName, OrderStatus.PENDING_PAYMENT, total, LocalDateTime.now().plusMinutes(1));
        for (CartItem item : cartItems) {
            OrderItem orderItem = new OrderItem(order, item.getProduct().getId(), item.getProduct().getName(), item.getQuantity(), item.getProduct().getPrice());
            order.addItem(orderItem);
        }
        OrderEntity savedOrder = orderRepository.save(order);
        cartItemRepository.deleteByUser(user);
        return savedOrder;
    }

    public OrderEntity completePayment(Long orderId, String username) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (!order.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("User does not match the order.");
        }
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException("Payment cannot be completed for this order.");
        }
        if (LocalDateTime.now().isAfter(order.getPaymentExpiresAt())) {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            return orderRepository.save(order);
        }
        order.setStatus(OrderStatus.AWAITING_OWNER_APPROVAL);
        return orderRepository.save(order);
    }

    @Transactional
    public OrderEntity respondToOrder(Long orderId, boolean approved, String ownerUsername) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (order.getOwner() == null || !order.getOwner().getUsername().equals(ownerUsername)) {
            throw new IllegalArgumentException("Only the restaurant owner can respond to this order.");
        }
        if (order.getStatus() != OrderStatus.AWAITING_OWNER_APPROVAL) {
            throw new IllegalArgumentException("Order can only be approved or rejected when awaiting approval.");
        }
        if (!approved) {
            order.setStatus(OrderStatus.OWNER_REJECTED);
            return orderRepository.save(order);
        }
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Ordered product not found."));
            if (product.getInventory() < item.getQuantity()) {
                order.setStatus(OrderStatus.OWNER_REJECTED);
                return orderRepository.save(order);
            }
            product.setInventory(product.getInventory() - item.getQuantity());
            productRepository.save(product);
        }
        order.setStatus(OrderStatus.COMPLETED);
        return orderRepository.save(order);
    }

    public List<OrderEntity> getUserOrders(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        List<OrderEntity> orders = orderRepository.findByUser(user);
        boolean expired = false;
        for (OrderEntity order : orders) {
            if (order.getStatus() == OrderStatus.PENDING_PAYMENT && order.getPaymentExpiresAt() != null
                    && LocalDateTime.now().isAfter(order.getPaymentExpiresAt())) {
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                expired = true;
            }
        }
        if (expired) {
            orderRepository.saveAll(orders);
        }
        return orders;
    }

    public List<OrderEntity> getOwnerPendingOrders(String username) {
        UserEntity owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Owner not found."));
        return orderRepository.findByOwnerAndStatus(owner, OrderStatus.AWAITING_OWNER_APPROVAL);
    }

    public List<OrderEntity> getOwnerOrders(String username) {
        UserEntity owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Owner not found."));
        List<OrderEntity> orders = orderRepository.findByOwner(owner);
        boolean expired = false;
        for (OrderEntity order : orders) {
            if (order.getStatus() == OrderStatus.PENDING_PAYMENT && order.getPaymentExpiresAt() != null
                    && LocalDateTime.now().isAfter(order.getPaymentExpiresAt())) {
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                expired = true;
            }
        }
        if (expired) {
            orderRepository.saveAll(orders);
        }
        return orders;
    }

    public void reorder(Long orderId, String username) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found."));
        if (!order.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("User does not own this order.");
        }
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(product -> {
                if (product.getInventory() > 0) {
                    CartItem cartItem = new CartItem(order.getUser(), product, Math.min(item.getQuantity(), product.getInventory()));
                    cartItemRepository.save(cartItem);
                }
            });
        }
    }
}
