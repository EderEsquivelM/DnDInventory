package com.luckyprogrammer.dnd_inventory_backend.dtos.request;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.luckyprogrammer.dnd_inventory_backend.enums.ItemType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "itemType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = UpdateItemRequest.General.class, name = "GENERAL"),
        @JsonSubTypes.Type(value = UpdateItemRequest.Weapon.class, name = "WEAPON"),
        @JsonSubTypes.Type(value = UpdateItemRequest.Armor.class, name = "ARMOR"),
        @JsonSubTypes.Type(value = UpdateItemRequest.TravelOption.class, name = "TRAVEL_OPTION")
})
public sealed interface UpdateItemRequest {

    String name();
    String description();
    Long price();
    BigDecimal weight();
    Long categoryId();

    ItemType targetType();

    record General(
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
            String name,

            String description,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId
    ) implements UpdateItemRequest {
       @Override
        public ItemType targetType() {
            return ItemType.GENERAL;
        }
    }

    record Weapon(
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
            String name,

            String description,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @Size(max = 20, message = "El dado de daño no puede superar los 20 caracteres")
            @Pattern(regexp = ".*\\S.*", message = "El dado de daño no puede estar en blanco")
            String damageDice,

            @Positive(message = "El id del tipo de daño debe ser positivo")
            Long damageTypeId,

            String properties
    ) implements UpdateItemRequest {
        @Override
        public ItemType targetType() {
            return ItemType.WEAPON;
        }
    }

    record Armor(
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
            String name,

            String description,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @Positive(message = "La clase de armadura debe ser mayor a 0")
            Integer armorClass,

            @Positive(message = "El requisito de fuerza debe ser mayor a 0")
            Integer strengthRequirement,

            Boolean stealthDisadvantage
    ) implements UpdateItemRequest {
        @Override
        public ItemType targetType() {
            return ItemType.ARMOR;
        }
    }

    record TravelOption(
            @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
            @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
            String name,

            String description,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            Long price,

            @DecimalMin(value = "0.00", message = "El peso no puede ser negativo")
            @Digits(integer = 4, fraction = 2, message = "El peso debe tener máximo 4 enteros y 2 decimales")
            BigDecimal weight,

            @Positive(message = "El id de categoría debe ser positivo")
            Long categoryId,

            @Size(max = 50, message = "La velocidad no puede superar los 50 caracteres")
            String speed,

            @PositiveOrZero(message = "La capacidad de carga no puede ser negativa")
            Integer carryingCapacity
    ) implements UpdateItemRequest {
        @Override
        public ItemType targetType() {
            return ItemType.TRAVEL_OPTION;
        }
    }

    
}