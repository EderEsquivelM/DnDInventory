package com.luckyprogrammer.dnd_inventory_backend.mappers;

import java.util.ArrayList;

import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategoryResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemClass;
import java.util.List;
import java.util.Objects;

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

    public List<String> updateEntity(
            Category existing,
            UpdateCategoryRequest request,
            ItemClass newItemClass) {

        List<String> changes = new ArrayList<>();

        if (request.name() != null) {
            String normalizedName = request.name().trim();
            if (!Objects.equals(normalizedName, existing.getName())) {
                existing.setName(normalizedName);
                changes.add("name");
            }
        }

        // Si UpdateCategoryRequest tiene description u otros campos, aplica el mismo
        // bloque:
        // if (request.description() != null && !Objects.equals(request.description(),
        // existing.getDescription())) {
        // existing.setDescription(request.description());
        // changes.add("description");
        // }

        if (newItemClass != null && !Objects.equals(newItemClass.getId(), existing.getItemClass().getId())) {
            existing.setItemClass(newItemClass);
            changes.add("itemClassId=" + newItemClass.getId());
        }

        return changes;
    }
}