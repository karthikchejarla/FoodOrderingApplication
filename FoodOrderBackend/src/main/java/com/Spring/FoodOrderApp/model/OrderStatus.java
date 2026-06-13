package com.Spring.FoodOrderApp.model;

public enum OrderStatus {
    PENDING_PAYMENT,
    PAYMENT_FAILED,
    AWAITING_OWNER_APPROVAL,
    OWNER_APPROVED,
    OWNER_REJECTED,
    COMPLETED
}
