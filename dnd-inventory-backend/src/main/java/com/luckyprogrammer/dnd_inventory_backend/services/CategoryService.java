package com.luckyprogrammer.dnd_inventory_backend.services;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategoryResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemClass;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.DuplicateResourceException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.CategoryMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.CategoryRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemClassRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.CategorySpecifications;

@Service
public class CategoryService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "enable");
    private static final int MAX_PAGE_SIZE = 100;

    private final CategoryRepository categoryRepository;
    private final ItemClassRepository itemClassRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(
            CategoryRepository categoryRepository,
            ItemClassRepository itemClassRepository,
            CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.itemClassRepository = itemClassRepository;
        this.categoryMapper = categoryMapper;
    }

    @Transactional(readOnly = true)
    public CategoryResponse getPublicCategoryById(Long id) {
        Category category = categoryRepository.findByIdAndEnableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getAdminCategoryById(Long id) {
        Category category = findCategoryOrThrow(id);
        return categoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> searchPublicCategories(
            String name,
            Long itemClassId,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return categoryRepository
                .findAll(CategorySpecifications.withFilters(name, true, itemClassId), pageable)
                .map(categoryMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponse> searchAdminCategories(
            String name,
            Boolean enable,
            Long itemClassId,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return categoryRepository
                .findAll(CategorySpecifications.withFilters(name, enable, itemClassId), pageable)
                .map(categoryMapper::toResponse);
    }

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        String normalizedName = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre '" + normalizedName + "'.");
        }

        ItemClass itemClass = findItemClassOrThrow(request.itemClassId());
        Category category = categoryMapper.toEntity(request, itemClass);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        Category existing = findCategoryOrThrow(id);

        if (request.name() != null) {
            String normalizedName = request.name().trim();
            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
                throw new DuplicateResourceException(
                        "Ya existe una categoría con el nombre '" + normalizedName + "'.");
            }
        }

        ItemClass newItemClass = request.itemClassId() != null
                ? findItemClassOrThrow(request.itemClassId())
                : null;

        categoryMapper.updateEntity(existing, request, newItemClass);
        return categoryMapper.toResponse(categoryRepository.save(existing));
    }

    @Transactional
    public CategoryResponse toggleCategory(Long id) {
        Category existing = findCategoryOrThrow(id);
        existing.setEnable(!existing.isEnable());
        return categoryMapper.toResponse(categoryRepository.save(existing));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category existing = findCategoryOrThrow(id);
        categoryRepository.delete(existing);
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
    }

    private ItemClass findItemClassOrThrow(Long itemClassId) {
        return itemClassRepository.findById(itemClassId)
                .orElseThrow(() -> new ResourceNotFoundException("Clase de ítem", itemClassId));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        if (page < 0) {
            throw new InvalidOperationException("El número de página no puede ser negativo.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidOperationException("El tamaño de página debe estar entre 1 y " + MAX_PAGE_SIZE + ".");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidOperationException(
                    "Campo de ordenamiento inválido: '" + sortBy + "'. Permitidos: " + ALLOWED_SORT_FIELDS);
        }

        Sort.Direction direction = parseSortDirection(sortDir);
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    private Sort.Direction parseSortDirection(String sortDir) {
        if ("asc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.ASC;
        }
        if ("desc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.DESC;
        }
        throw new InvalidOperationException(
                "Dirección de ordenamiento inválida: '" + sortDir + "'. Usa 'asc' o 'desc'.");
    }
}