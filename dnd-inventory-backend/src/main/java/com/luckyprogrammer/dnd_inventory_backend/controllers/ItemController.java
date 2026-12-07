package com.luckyprogrammer.dnd_inventory_backend.controllers;

import java.math.BigDecimal;
import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemResponse;
import com.luckyprogrammer.dnd_inventory_backend.enums.ItemType;
import com.luckyprogrammer.dnd_inventory_backend.services.ItemService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/dnd/v1/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<Page<ItemResponse>> searchPublicItems(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) BigDecimal minWeight,
            @RequestParam(required = false) BigDecimal maxWeight,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long itemClassId,
            @RequestParam(required = false) ItemType itemType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Page<ItemResponse> items = itemService.searchPublicItems(
                name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, itemType,
                page, size, sortBy, sortDir);

        return ResponseEntity.ok(items);
    }

    @Hidden
    @GetMapping("/admin")
    public ResponseEntity<Page<ItemResponse>> searchAdminItems(
            @RequestParam(required = false) Boolean enable,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) BigDecimal minWeight,
            @RequestParam(required = false) BigDecimal maxWeight,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long itemClassId,
            @RequestParam(required = false) ItemType itemType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Page<ItemResponse> items = itemService.searchAdminItems(
                enable, name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, itemType,
                page, size, sortBy, sortDir);

        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getPublicItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getPublicItemById(id));
    }

    @Hidden
    @GetMapping("/admin/{id}")
    public ResponseEntity<ItemResponse> getAdminItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getAdminItemById(id));
    }

    @Hidden
    @PostMapping
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody CreateItemRequest request) {
        ItemResponse created = itemService.createItem(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Hidden
    @PatchMapping("/{id}")
    public ResponseEntity<ItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateItemRequest request) {

        return ResponseEntity.ok(itemService.updateItem(id, request));
    }

    @Hidden
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ItemResponse> toggleItem(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.toggleItem(id));
    }

    @Hidden
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}