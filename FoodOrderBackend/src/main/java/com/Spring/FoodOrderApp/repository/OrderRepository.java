package com.Spring.FoodOrderApp.repository;

import com.Spring.FoodOrderApp.model.OrderEntity;
import com.Spring.FoodOrderApp.model.OrderStatus;
import com.Spring.FoodOrderApp.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByUser(UserEntity user);
    List<OrderEntity> findByOwner(UserEntity owner);
    List<OrderEntity> findByOwnerAndStatus(UserEntity owner, OrderStatus status);
}
