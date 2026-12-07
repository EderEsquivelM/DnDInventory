package com.luckyprogrammer.dnd_inventory_backend.mappers;

import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.UserResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.isEnable(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}