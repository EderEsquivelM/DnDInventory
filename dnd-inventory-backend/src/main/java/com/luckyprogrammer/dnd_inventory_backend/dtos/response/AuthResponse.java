package com.luckyprogrammer.dnd_inventory_backend.dtos.response;

import com.luckyprogrammer.dnd_inventory_backend.enums.Role;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        AuthUserSummary user) {

    public record AuthUserSummary(
            Long id,
            String username,
            Role role) {
    }
}