package com.luckyprogrammer.dnd_inventory_backend.mappers;

import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategoryResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemClass;

@Component
public class CategoryMapper {

    private final CatalogMapper catalogMapper;

    public CategoryMapper(CatalogMapper catalogMapper) {
        this.catalogMapper = catalogMapper;
    }

    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.isEnable(),
                catalogMapper.toItemClassResponse(category.getItemClass()));
    }

    public Category toEntity(CreateCategoryRequest request, ItemClass itemClass) {
        Category category = new Category();
        category.setName(request.name().trim());
        category.setItemClass(itemClass);
        return category;
    }

    public void updateEntity(Category existingCategory, UpdateCategoryRequest request, ItemClass newItemClass) {
        if (request.name() != null) {
            existingCategory.setName(request.name().trim());
        }
        if (newItemClass != null) {
            existingCategory.setItemClass(newItemClass);
        }
    }
}