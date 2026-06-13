package com.Spring.FoodOrderApp.dto;

import com.Spring.FoodOrderApp.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {
    private Long id;
    private String restaurantName;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime paymentExpiresAt;
    private LocalDateTime createdAt;
    private List<CartItemDetail> items;

    public OrderResponse() {}

    public OrderResponse(Long id, String restaurantName, OrderStatus status, BigDecimal totalAmount, LocalDateTime paymentExpiresAt, LocalDateTime createdAt, List<CartItemDetail> items) {
        this.id = id;
        this.restaurantName = restaurantName;
        this.status = status;
        this.totalAmount = totalAmount;
        this.paymentExpiresAt = paymentExpiresAt;
        this.createdAt = createdAt;
        this.items = items;
    }

    public static class CartItemDetail {
        private String productName;
        private Integer quantity;
        private BigDecimal price;

        public CartItemDetail() {}

        public CartItemDetail(String productName, Integer quantity, BigDecimal price) {
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getPaymentExpiresAt() {
        return paymentExpiresAt;
    }

    public void setPaymentExpiresAt(LocalDateTime paymentExpiresAt) {
        this.paymentExpiresAt = paymentExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<CartItemDetail> getItems() {
        return items;
    }

    public void setItems(List<CartItemDetail> items) {
        this.items = items;
    }
}
