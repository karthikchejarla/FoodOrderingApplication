package com.Spring.FoodOrderApp.repository;

import com.Spring.FoodOrderApp.model.Product;
import com.Spring.FoodOrderApp.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByRestaurantNameContainingIgnoreCase(String restaurantName);
    List<Product> findByName(String name);
    List<Product> findByOwner(UserEntity owner);
}
