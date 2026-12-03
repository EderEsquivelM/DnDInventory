package com.luckyprogrammer.dnd_inventory_backend.dtos.response;

public record CategoryResponse(
        Long id,
        String name,
        boolean enable,
        ItemClassResponse itemClass
) {
}