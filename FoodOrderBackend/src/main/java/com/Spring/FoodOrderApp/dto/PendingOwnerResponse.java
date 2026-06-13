package com.Spring.FoodOrderApp.dto;

public class PendingOwnerResponse {
    private Long id;
    private String username;
    private String restaurantName;

    public PendingOwnerResponse() {}

    public PendingOwnerResponse(Long id, String username, String restaurantName) {
        this.id = id;
        this.username = username;
        this.restaurantName = restaurantName;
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

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }
}
