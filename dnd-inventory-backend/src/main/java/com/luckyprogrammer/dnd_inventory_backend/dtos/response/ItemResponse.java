package com.luckyprogrammer.dnd_inventory_backend.dtos.response;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "itemType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ItemResponse.General.class, name = "GENERAL"),
        @JsonSubTypes.Type(value = ItemResponse.Weapon.class, name = "WEAPON"),
        @JsonSubTypes.Type(value = ItemResponse.Armor.class, name = "ARMOR"),
        @JsonSubTypes.Type(value = ItemResponse.TravelOption.class, name = "TRAVEL_OPTION")
})
public sealed interface ItemResponse {

    Long id();
    String name();
    String description();
    Long price();
    BigDecimal weight();
    boolean enable();
    CategorySummaryResponse category();

    record General(
            Long id,
            String name,
            String description,
            Long price,
            BigDecimal weight,
            boolean enable,
            CategorySummaryResponse category
    ) implements ItemResponse {
    }

    record Weapon(
            Long id,
            String name,
            String description,
            Long price,
            BigDecimal weight,
            boolean enable,
            CategorySummaryResponse category,
            String damageDice,
            DamageTypeResponse damageType,
            String properties
    ) implements ItemResponse {
    }

    record Armor(
            Long id,
            String name,
            String description,
            Long price,
            BigDecimal weight,
            boolean enable,
            CategorySummaryResponse category,
            Integer armorClass,
            Integer strengthRequirement,
            boolean stealthDisadvantage
    ) implements ItemResponse {
    }

    record TravelOption(
            Long id,
            String name,
            String description,
            Long price,
            BigDecimal weight,
            boolean enable,
            CategorySummaryResponse category,
            String speed,
            Integer carryingCapacity
    ) implements ItemResponse {
    }
}