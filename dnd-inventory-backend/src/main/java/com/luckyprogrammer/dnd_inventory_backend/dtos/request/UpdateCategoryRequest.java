package com.luckyprogrammer.dnd_inventory_backend.dtos.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
        String name,

        @Positive(message = "El id de la clase de ítem debe ser un número positivo")
        Long itemClassId
) {
}