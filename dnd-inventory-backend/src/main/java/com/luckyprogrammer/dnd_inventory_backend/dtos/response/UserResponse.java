package com.luckyprogrammer.dnd_inventory_backend.dtos.response;

import java.time.LocalDateTime;

import com.luckyprogrammer.dnd_inventory_backend.enums.Role;

public record UserResponse(
        Long id,
        String username,
        Role role,
        boolean enable,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}