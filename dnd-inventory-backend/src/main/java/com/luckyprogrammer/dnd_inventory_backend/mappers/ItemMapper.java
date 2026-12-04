package com.luckyprogrammer.dnd_inventory_backend.mappers;

import java.util.ArrayList;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategorySummaryResponse;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Armor;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.DamageType;
import com.luckyprogrammer.dnd_inventory_backend.entities.Item;
import com.luckyprogrammer.dnd_inventory_backend.entities.TravelOption;
import com.luckyprogrammer.dnd_inventory_backend.entities.Weapon;

import java.util.List;
import java.util.Objects;

@Component
public class ItemMapper {

    private final CatalogMapper catalogMapper;

    public ItemMapper(CatalogMapper catalogMapper) {
        this.catalogMapper = catalogMapper;
    }

    public ItemResponse toResponse(Item item) {
        if (item == null) {
            return null;
        }

        Item target = (Item) Hibernate.unproxy(item);
        CategorySummaryResponse category = target.getCategory() != null
                ? new CategorySummaryResponse(target.getCategory().getId(), target.getCategory().getName())
                : null;

        return switch (target) {
            case Weapon weapon -> new ItemResponse.Weapon(
                    weapon.getId(),
                    weapon.getName(),
                    weapon.getDescription(),
                    weapon.getPrice(),
                    weapon.getWeight(),
                    weapon.isEnable(),
                    category,
                    weapon.getDamageDice(),
                    catalogMapper.toDamageTypeResponse(weapon.getDamageType()),
                    weapon.getProperties());
            case Armor armor -> new ItemResponse.Armor(
                    armor.getId(),
                    armor.getName(),
                    armor.getDescription(),
                    armor.getPrice(),
                    armor.getWeight(),
                    armor.isEnable(),
                    category,
                    armor.getArmorClass(),
                    armor.getStrengthRequirement(),
                    armor.isStealthDisadvantage());
            case TravelOption travel -> new ItemResponse.TravelOption(
                    travel.getId(),
                    travel.getName(),
                    travel.getDescription(),
                    travel.getPrice(),
                    travel.getWeight(),
                    travel.isEnable(),
                    category,
                    travel.getSpeed(),
                    travel.getCarryingCapacity());
            default -> new ItemResponse.General(
                    target.getId(),
                    target.getName(),
                    target.getDescription(),
                    target.getPrice(),
                    target.getWeight(),
                    target.isEnable(),
                    category);
        };
    }

    public Item toEntity(CreateItemRequest request, Category category, DamageType damageType) {
        return switch (request) {
            case CreateItemRequest.General req -> {
                Item item = new Item();
                applyBaseCreate(item, req, category);
                yield item;
            }
            case CreateItemRequest.Weapon req -> {
                Weapon weapon = new Weapon();
                applyBaseCreate(weapon, req, category);
                weapon.setDamageDice(req.damageDice().trim());
                weapon.setDamageType(damageType);
                weapon.setProperties(trimToNull(req.properties()));
                yield weapon;
            }
            case CreateItemRequest.Armor req -> {
                Armor armor = new Armor();
                applyBaseCreate(armor, req, category);
                armor.setArmorClass(req.armorClass());
                armor.setStrengthRequirement(req.strengthRequirement());
                armor.setStealthDisadvantage(req.stealthDisadvantage());
                yield armor;
            }
            case CreateItemRequest.TravelOption req -> {
                TravelOption travel = new TravelOption();
                applyBaseCreate(travel, req, category);
                travel.setSpeed(trimToNull(req.speed()));
                travel.setCarryingCapacity(req.carryingCapacity());
                yield travel;
            }
        };
    }

    public List<String> updateEntity(
            Item existing,
            UpdateItemRequest request,
            Category newCategory,
            DamageType newDamageType) {

        Item target = (Item) Hibernate.unproxy(existing);
        List<String> changes = new ArrayList<>();

        // Campos comunes de Item
        if (request.name() != null) {
            String normalizedName = request.name().trim();
            if (!Objects.equals(normalizedName, target.getName())) {
                target.setName(normalizedName);
                changes.add("name");
            }
        }

        if (request.description() != null) {
            String normalizedDescription = trimToNull(request.description());
            if (!Objects.equals(normalizedDescription, target.getDescription())) {
                target.setDescription(normalizedDescription);
                changes.add("description");
            }
        }

        if (request.price() != null && !Objects.equals(request.price(), target.getPrice())) {
            target.setPrice(request.price());
            changes.add("price");
        }

        if (request.weight() != null
                && (target.getWeight() == null || target.getWeight().compareTo(request.weight()) != 0)) {
            target.setWeight(request.weight());
            changes.add("weight");
        }

        if (newCategory != null
                && (target.getCategory() == null
                        || !Objects.equals(newCategory.getId(), target.getCategory().getId()))) {
            target.setCategory(newCategory);
            changes.add("categoryId=" + newCategory.getId());
        }

        // Campos específicos por subtipo
        if (target instanceof Weapon weapon && request instanceof UpdateItemRequest.Weapon weaponReq) {
            if (weaponReq.damageDice() != null) {
                String normalizedDice = weaponReq.damageDice().trim();
                if (!Objects.equals(normalizedDice, weapon.getDamageDice())) {
                    weapon.setDamageDice(normalizedDice);
                    changes.add("damageDice");
                }
            }

            if (newDamageType != null
                    && (weapon.getDamageType() == null
                            || !Objects.equals(newDamageType.getId(), weapon.getDamageType().getId()))) {
                weapon.setDamageType(newDamageType);
                changes.add("damageTypeId=" + newDamageType.getId());
            }

            if (weaponReq.properties() != null) {
                String normalizedProperties = trimToNull(weaponReq.properties());
                if (!Objects.equals(normalizedProperties, weapon.getProperties())) {
                    weapon.setProperties(normalizedProperties);
                    changes.add("properties");
                }
            }
        } else if (target instanceof Armor armor && request instanceof UpdateItemRequest.Armor armorReq) {
            if (armorReq.armorClass() != null && !Objects.equals(armorReq.armorClass(), armor.getArmorClass())) {
                armor.setArmorClass(armorReq.armorClass());
                changes.add("armorClass");
            }

            if (armorReq.strengthRequirement() != null
                    && !Objects.equals(armorReq.strengthRequirement(), armor.getStrengthRequirement())) {
                armor.setStrengthRequirement(armorReq.strengthRequirement());
                changes.add("strengthRequirement");
            }

            if (armorReq.stealthDisadvantage() != null
                    && !Objects.equals(armorReq.stealthDisadvantage(), armor.isStealthDisadvantage())) {
                armor.setStealthDisadvantage(armorReq.stealthDisadvantage());
                changes.add("stealthDisadvantage");
            }
        } else if (target instanceof TravelOption travel
                && request instanceof UpdateItemRequest.TravelOption travelReq) {
            if (travelReq.speed() != null) {
                String normalizedSpeed = trimToNull(travelReq.speed());
                if (!Objects.equals(normalizedSpeed, travel.getSpeed())) {
                    travel.setSpeed(normalizedSpeed);
                    changes.add("speed");
                }
            }

            if (travelReq.carryingCapacity() != null
                    && !Objects.equals(travelReq.carryingCapacity(), travel.getCarryingCapacity())) {
                travel.setCarryingCapacity(travelReq.carryingCapacity());
                changes.add("carryingCapacity");
            }
        }

        return changes;
    }

    private void applyBaseCreate(Item item, CreateItemRequest request, Category category) {
        item.setName(request.name().trim());
        item.setDescription(trimToNull(request.description()));
        item.setPrice(request.price());
        item.setWeight(request.weight());
        item.setCategory(category);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}