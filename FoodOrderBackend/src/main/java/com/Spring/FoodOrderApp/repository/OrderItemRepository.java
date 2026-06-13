package com.Spring.FoodOrderApp.repository;

import com.Spring.FoodOrderApp.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
