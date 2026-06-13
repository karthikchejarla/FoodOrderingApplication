package com.Spring.FoodOrderApp.controller;

import com.Spring.FoodOrderApp.dto.ApiResponse;
import com.Spring.FoodOrderApp.dto.AuthResponse;
import com.Spring.FoodOrderApp.dto.LoginRequest;
import com.Spring.FoodOrderApp.dto.PendingOwnerResponse;
import com.Spring.FoodOrderApp.dto.RegisterRequest;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            UserEntity user = authService.register(request);
            return ResponseEntity.ok(new ApiResponse(true, "Registration successful. Please wait for owner approval if you registered as a restaurant owner."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        UserEntity user = authService.login(request.getUsername(), request.getPassword());
        if (user == null) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid username or password."));
        }
        String message = "Login successful.";
        if (user.getRole().name().equals("RESTAURANT_OWNER") && !user.isApproved()) {
            message = "Owner registration pending approval.";
        } else if (user.getRole().name().equals("SUPER_ADMIN")) {
            message = "Superadmin login successful. Redirect to superadmin dashboard.";
        }
        return ResponseEntity.ok(new AuthResponse(user.getId(), user.getUsername(), user.getRole(), user.isApproved(), user.getRestaurantName(), message));
    }

    @GetMapping("/pending-owners")
    public List<PendingOwnerResponse> getPendingOwners() {
        return authService.getPendingOwners().stream()
                .map(owner -> new PendingOwnerResponse(owner.getId(), owner.getUsername(), owner.getRestaurantName()))
                .collect(Collectors.toList());
    }

    @PostMapping("/owners/{id}/approve")
    public ResponseEntity<?> approveOwner(@PathVariable Long id, @RequestParam boolean approved) {
        try {
            UserEntity owner = authService.approveOwner(id, approved);
            String message = approved ? "Owner approved." : "Owner rejected.";
            return ResponseEntity.ok(new ApiResponse(true, message + " " + owner.getUsername()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
