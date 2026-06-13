package com.Spring.FoodOrderApp.service;

import com.Spring.FoodOrderApp.dto.ProductRequest;
import com.Spring.FoodOrderApp.model.Product;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(ProductRequest request, UserEntity owner) {
        if (owner == null || owner.getRole() != com.Spring.FoodOrderApp.model.Role.RESTAURANT_OWNER || !owner.isApproved()) {
            throw new IllegalArgumentException("Only approved restaurant owners can add products.");
        }
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getInventory(),
                owner.getRestaurantName(),
                owner
        );
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> searchByRestaurant(String restaurantName) {
        return productRepository.findByRestaurantNameContainingIgnoreCase(restaurantName == null ? "" : restaurantName);
    }

    public List<Product> getProductsByOwner(UserEntity owner) {
        return productRepository.findByOwner(owner);
    }
}
