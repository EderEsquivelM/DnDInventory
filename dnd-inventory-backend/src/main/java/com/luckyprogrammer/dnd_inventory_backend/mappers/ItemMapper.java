package com.luckyprogrammer.dnd_inventory_backend.mappers;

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
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;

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

    public void updateEntity(
            Item existingItem,
            UpdateItemRequest request,
            Category newCategory,
            DamageType newDamageType) {

        Item target = (Item) Hibernate.unproxy(existingItem);

        switch (request) {
            case UpdateItemRequest.General req -> {
                if (target.getClass() != Item.class) {
                    throw typeMismatchException(target, "GENERAL");
                }
                applyBaseUpdate(target, req, newCategory);
            }
            case UpdateItemRequest.Weapon req -> {
                if (!(target instanceof Weapon weapon)) {
                    throw typeMismatchException(target, "WEAPON");
                }
                applyBaseUpdate(weapon, req, newCategory);
                if (req.damageDice() != null) {
                    weapon.setDamageDice(req.damageDice().trim());
                }
                if (newDamageType != null) {
                    weapon.setDamageType(newDamageType);
                }
                if (req.properties() != null) {
                    weapon.setProperties(trimToNull(req.properties()));
                }
            }
            case UpdateItemRequest.Armor req -> {
                if (!(target instanceof Armor armor)) {
                    throw typeMismatchException(target, "ARMOR");
                }
                applyBaseUpdate(armor, req, newCategory);
                if (req.armorClass() != null) {
                    armor.setArmorClass(req.armorClass());
                }
                if (req.strengthRequirement() != null) {
                    armor.setStrengthRequirement(req.strengthRequirement());
                }
                if (req.stealthDisadvantage() != null) {
                    armor.setStealthDisadvantage(req.stealthDisadvantage());
                }
            }
            case UpdateItemRequest.TravelOption req -> {
                if (!(target instanceof TravelOption travel)) {
                    throw typeMismatchException(target, "TRAVEL_OPTION");
                }
                applyBaseUpdate(travel, req, newCategory);
                if (req.speed() != null) {
                    travel.setSpeed(trimToNull(req.speed()));
                }
                if (req.carryingCapacity() != null) {
                    travel.setCarryingCapacity(req.carryingCapacity());
                }
            }
        }
    }

    private void applyBaseCreate(Item item, CreateItemRequest request, Category category) {
        item.setName(request.name().trim());
        item.setDescription(trimToNull(request.description()));
        item.setPrice(request.price());
        item.setWeight(request.weight());
        item.setCategory(category);
    }

    private void applyBaseUpdate(Item item, UpdateItemRequest request, Category newCategory) {
        if (request.name() != null) {
            item.setName(request.name().trim());
        }
        if (request.description() != null) {
            item.setDescription(trimToNull(request.description()));
        }
        if (request.price() != null) {
            item.setPrice(request.price());
        }
        if (request.weight() != null) {
            item.setWeight(request.weight());
        }
        if (newCategory != null) {
            item.setCategory(newCategory);
        }
    }

    private InvalidOperationException typeMismatchException(Item existingItem, String requestedType) {
        return new InvalidOperationException(
                "No se puede actualizar un ítem de tipo " + resolveItemType(existingItem)
                        + " con una petición de tipo " + requestedType + ".");
    }

    private String resolveItemType(Item item) {
        return switch (item) {
            case Weapon _ -> "WEAPON";
            case Armor _ -> "ARMOR";
            case TravelOption _ -> "TRAVEL_OPTION";
            default -> "GENERAL";
        };
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}