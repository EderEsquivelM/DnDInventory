package com.luckyprogrammer.dnd_inventory_backend.enums;

import com.luckyprogrammer.dnd_inventory_backend.entities.Armor;
import com.luckyprogrammer.dnd_inventory_backend.entities.Item;
import com.luckyprogrammer.dnd_inventory_backend.entities.TravelOption;
import com.luckyprogrammer.dnd_inventory_backend.entities.Weapon;

public enum ItemType {
    GENERAL(Item.class),
    WEAPON(Weapon.class),
    ARMOR(Armor.class),
    TRAVEL_OPTION(TravelOption.class);

    private final Class<? extends Item> entityClass;

    ItemType(Class<? extends Item> entityClass) {
        this.entityClass = entityClass;
    }

    public Class<? extends Item> getEntityClass() {
        return entityClass;
    }
}