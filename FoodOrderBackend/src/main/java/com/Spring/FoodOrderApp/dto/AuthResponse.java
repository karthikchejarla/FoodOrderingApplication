package com.Spring.FoodOrderApp.dto;

import com.Spring.FoodOrderApp.model.Role;

public class AuthResponse {
    private Long id;
    private String username;
    private Role role;
    private boolean approved;
    private String restaurantName;
    private String message;

    public AuthResponse() {}

    public AuthResponse(Long id, String username, Role role, boolean approved, String restaurantName, String message) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.approved = approved;
        this.restaurantName = restaurantName;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
