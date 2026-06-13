package com.Spring.FoodOrderApp.repository;

import com.Spring.FoodOrderApp.model.CartItem;
import com.Spring.FoodOrderApp.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(UserEntity user);
    List<CartItem> findByUserAndProductId(UserEntity user, Long productId);
    void deleteByUser(UserEntity user);
    void deleteByUserAndProductId(UserEntity user, Long productId);
}
