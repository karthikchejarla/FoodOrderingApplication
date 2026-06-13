package com.Spring.FoodOrderApp.controller;

import com.Spring.FoodOrderApp.dto.ApiResponse;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthService authService;

    public AdminController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/pending-owners")
    public List<ApiResponse> getPendingOwners() {
        return authService.getPendingOwners().stream()
                .map(owner -> new ApiResponse(false, owner.getUsername() + " (" + owner.getRestaurantName() + ")"))
                .collect(Collectors.toList());
    }

    @PostMapping("/owners/{id}/approve")
    public ResponseEntity<?> approveOwner(@PathVariable Long id) {
        try {
            authService.approveOwner(id, true);
            return ResponseEntity.ok(new ApiResponse(true, "Owner approved."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }

    @PostMapping("/owners/{id}/reject")
    public ResponseEntity<?> rejectOwner(@PathVariable Long id) {
        try {
            authService.approveOwner(id, false);
            return ResponseEntity.ok(new ApiResponse(true, "Owner rejected."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage()));
        }
    }
}
