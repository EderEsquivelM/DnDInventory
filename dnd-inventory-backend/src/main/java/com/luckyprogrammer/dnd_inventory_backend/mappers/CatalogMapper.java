package com.luckyprogrammer.dnd_inventory_backend.mappers;

import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.DamageTypeResponse;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemClassResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.DamageType;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemClass;

@Component
public class CatalogMapper {

    public ItemClassResponse toItemClassResponse(ItemClass itemClass) {
        if (itemClass == null) {
            return null;
        }
        return new ItemClassResponse(itemClass.getId(), itemClass.getName());
    }

    public DamageTypeResponse toDamageTypeResponse(DamageType damageType) {
        if (damageType == null) {
            return null;
        }
        return new DamageTypeResponse(damageType.getId(), damageType.getName());
    }
}