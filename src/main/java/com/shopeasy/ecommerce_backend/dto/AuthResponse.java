package com.shopeasy.ecommerce_backend.dto;

public record AuthResponse(String token, UserResponse user) {
}
