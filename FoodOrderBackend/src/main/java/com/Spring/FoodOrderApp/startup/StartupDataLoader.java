package com.Spring.FoodOrderApp.startup;

import com.Spring.FoodOrderApp.model.Product;
import com.Spring.FoodOrderApp.model.Role;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.repository.ProductRepository;
import com.Spring.FoodOrderApp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

public class StartupDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public StartupDataLoader(UserRepository userRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("superadmin").isEmpty()) {
            UserEntity superAdmin = new UserEntity("superadmin", "superadmin", Role.SUPER_ADMIN, true, null);
            userRepository.save(superAdmin);
        }
        if (userRepository.findByUsername("tastyowner").isEmpty()) {
            UserEntity owner = new UserEntity("tastyowner", "owner123", Role.RESTAURANT_OWNER, true, "Tasty Restaurant");
            owner = userRepository.save(owner);
            List<Product> products = List.of(
                    new Product("Cheese Burger", "Juicy burger with melted cheese", new BigDecimal("99.00"), 20, owner.getRestaurantName(), owner),
                    new Product("Veg Pizza", "Crispy pizza with fresh vegetables", new BigDecimal("149.00"), 15, owner.getRestaurantName(), owner),
                    new Product("Cola", "Chilled soft drink", new BigDecimal("29.00"), 50, owner.getRestaurantName(), owner)
            );
            productRepository.saveAll(products);
        }
    }
}
