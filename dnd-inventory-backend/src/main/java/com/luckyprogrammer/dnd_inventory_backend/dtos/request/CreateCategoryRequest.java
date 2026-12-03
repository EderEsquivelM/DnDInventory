package com.luckyprogrammer.dnd_inventory_backend.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String name,

        @NotNull(message = "El id de la clase de ítem es obligatorio")
        @Positive(message = "El id de la clase de ítem debe ser un número positivo")
        Long itemClassId
) {
}
