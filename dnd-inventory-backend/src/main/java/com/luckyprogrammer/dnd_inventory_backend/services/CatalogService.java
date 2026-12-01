package com.luckyprogrammer.dnd_inventory_backend.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.DamageTypeResponse;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemClassResponse;
import com.luckyprogrammer.dnd_inventory_backend.mappers.CatalogMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.DamageTypeRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemClassRepository;

@Service
public class CatalogService {

    private final ItemClassRepository itemClassRepository;
    private final DamageTypeRepository damageTypeRepository;
    private final CatalogMapper catalogMapper;

    public CatalogService(
            ItemClassRepository itemClassRepository,
            DamageTypeRepository damageTypeRepository,
            CatalogMapper catalogMapper) {
        this.itemClassRepository = itemClassRepository;
        this.damageTypeRepository = damageTypeRepository;
        this.catalogMapper = catalogMapper;
    }

    @Transactional(readOnly = true)
    public List<ItemClassResponse> getAllItemClasses() {
        return itemClassRepository.findAllByOrderByNameAsc()
                .stream()
                .map(catalogMapper::toItemClassResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DamageTypeResponse> getAllDamageTypes() {
        return damageTypeRepository.findAllByOrderByNameAsc()
                .stream()
                .map(catalogMapper::toDamageTypeResponse)
                .toList();
    }
}