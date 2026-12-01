package com.luckyprogrammer.dnd_inventory_backend.dtos.request;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "itemType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CreateItemRequest.General.class, name = "GENERAL"),
        @JsonSubTypes.Type(value = CreateItemRequest.Weapon.class, name = "WEAPON"),
        @JsonSubTypes.Type(value = CreateItemRequest.Armor.class, name = "ARMOR"),
        @JsonSubTypes.Type(value = CreateItemRequest.TravelOption.class, name = "TRAVEL_OPTION")
})
public sealed interface CreateItemRequest {

    String name();
    String description();
    Long price();
    BigDecimal weight();
    Long categoryId();

    record General(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            String name,

            String description,

            @NotNull(message = "El precio es obligatorio")
            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @NotNull(message = "La categoría es obligatoria")
            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId
    ) implements CreateItemRequest {
    }

    record Weapon(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            String name,

            String description,

            @NotNull(message = "El precio es obligatorio")
            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @NotNull(message = "La categoría es obligatoria")
            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @NotBlank(message = "El dado de daño es obligatorio")
            @Size(max = 20, message = "El dado de daño no puede superar los 20 caracteres")
            String damageDice,

            @Positive(message = "El id del tipo de daño debe ser positivo")
            Long damageTypeId,

            String properties
    ) implements CreateItemRequest {
    }

    record Armor(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            String name,

            String description,

            @NotNull(message = "El precio es obligatorio")
            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @NotNull(message = "La categoría es obligatoria")
            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @NotNull(message = "La clase de armadura (AC) es obligatoria")
            @Positive(message = "La clase de armadura debe ser mayor a 0")
            Integer armorClass,

            @Positive(message = "El requisito de fuerza debe ser mayor a 0")
            Integer strengthRequirement,

            @NotNull(message = "Debe indicar si tiene desventaja en sigilo")
            Boolean stealthDisadvantage
    ) implements CreateItemRequest {
    }

    record TravelOption(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            String name,

            String description,

            @NotNull(message = "El precio es obligatorio")
            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @NotNull(message = "La categoría es obligatoria")
            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @Size(max = 50, message = "La velocidad no puede superar los 50 caracteres")
            String speed,

            @PositiveOrZero(message = "La capacidad de carga no puede ser negativa")
            Integer carryingCapacity
    ) implements CreateItemRequest {
    }
}