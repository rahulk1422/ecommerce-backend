package com.shopeasy.ecommerce_backend.dto;

import com.shopeasy.ecommerce_backend.entity.Role;

public record UserResponse(Long id, String name, String email, Role role) {
}
