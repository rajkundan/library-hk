package com.rlsf.harikaushal.model.enums;

public enum PaymentStatus {

    PENDING("Payment Pending"),
    SUCCESS("Payment Successful"),
    FAILED("Payment Failed"),
    REFUNDED("Payment Refunded");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
