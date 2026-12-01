package com.luckyprogrammer.dnd_inventory_backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.DamageTypeResponse;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemClassResponse;
import com.luckyprogrammer.dnd_inventory_backend.services.CatalogService;

@RestController
@RequestMapping("/dnd/v1")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/item-classes")
    public ResponseEntity<List<ItemClassResponse>> getAllItemClasses() {
        return ResponseEntity.ok(catalogService.getAllItemClasses());
    }

    @GetMapping("/damage-types")
    public ResponseEntity<List<DamageTypeResponse>> getAllDamageTypes() {
        return ResponseEntity.ok(catalogService.getAllDamageTypes());
    }
}