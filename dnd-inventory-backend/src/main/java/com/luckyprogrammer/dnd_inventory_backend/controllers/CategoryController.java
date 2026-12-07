package com.luckyprogrammer.dnd_inventory_backend.controllers;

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

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategoryResponse;
import com.luckyprogrammer.dnd_inventory_backend.services.CategoryService;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/dnd/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> searchPublicCategories(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long itemClassId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        return ResponseEntity.ok(
                categoryService.searchPublicCategories(name, itemClassId, page, size, sortBy, sortDir));
    }

    @Hidden
    @GetMapping("/admin")
    public ResponseEntity<Page<CategoryResponse>> searchAdminCategories(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean enable,
            @RequestParam(required = false) Long itemClassId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        return ResponseEntity.ok(
                categoryService.searchAdminCategories(name, enable, itemClassId, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getPublicCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getPublicCategoryById(id));
    }

    @Hidden
    @GetMapping("/admin/{id}")
    public ResponseEntity<CategoryResponse> getAdminCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getAdminCategoryById(id));
    }

    @Hidden
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        CategoryResponse created = categoryService.createCategory(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @Hidden
    @PatchMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryRequest request) {

        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    @Hidden
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<CategoryResponse> toggleCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.toggleCategory(id));
    }

    @Hidden
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}