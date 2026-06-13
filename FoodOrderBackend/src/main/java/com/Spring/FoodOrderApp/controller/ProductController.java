package com.Spring.FoodOrderApp.controller;

import com.Spring.FoodOrderApp.dto.ApiResponse;
import com.Spring.FoodOrderApp.dto.ProductRequest;
import com.Spring.FoodOrderApp.model.Product;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.service.AuthService;
import com.Spring.FoodOrderApp.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final AuthService authService;

    public ProductController(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    @GetMapping
    public List<Product> getProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/search")
    public List<Product> searchByRestaurant(@RequestParam(required = false) String restaurantName) {
        return productService.searchByRestaurant(restaurantName);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody ProductRequest request) {
        try {
            UserEntity owner = authService.findByUsername(request.getUsername());
            Product product = productService.addProduct(request, owner);
            return ResponseEntity.ok(product);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @GetMapping("/owner/{username}")
    public List<Product> getOwnerProducts(@PathVariable String username) {
        UserEntity owner = authService.findByUsername(username);
        return productService.getProductsByOwner(owner);
    }
}
