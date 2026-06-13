package com.Spring.FoodOrderApp.service;

import com.Spring.FoodOrderApp.dto.RegisterRequest;
import com.Spring.FoodOrderApp.model.Role;
import com.Spring.FoodOrderApp.model.UserEntity;
import com.Spring.FoodOrderApp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity register(RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }
        Role role = Role.USER;
        try {
            role = Role.valueOf(request.getRole());
        } catch (Exception ignored) {
            role = Role.USER;
        }
        boolean approved = role != Role.RESTAURANT_OWNER;
        if (role == Role.RESTAURANT_OWNER && (request.getRestaurantName() == null || request.getRestaurantName().isBlank())) {
            throw new IllegalArgumentException("Restaurant name is required for restaurant owner registration.");
        }
        UserEntity user = new UserEntity(request.getUsername(), request.getPassword(), role, approved, request.getRestaurantName());
        return userRepository.save(user);
    }

    public UserEntity login(String username, String password) {
        // allow a hardcoded superadmin login (not persisted)
        if ("superadmin".equals(username) && "superadmin".equals(password)) {
            return new UserEntity("superadmin", "superadmin", Role.SUPER_ADMIN, true, null);
        }
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .orElse(null);
    }

    public List<UserEntity> getPendingOwners() {
        return userRepository.findByRoleAndApproved(Role.RESTAURANT_OWNER, false);
    }

    public UserEntity approveOwner(Long ownerId, boolean approved) {
        return userRepository.findById(ownerId).map(owner -> {
            owner.setApproved(approved);
            return userRepository.save(owner);
        }).orElseThrow(() -> new IllegalArgumentException("Owner not found"));
    }

    public UserEntity findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}
