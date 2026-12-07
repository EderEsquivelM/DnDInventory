package com.luckyprogrammer.dnd_inventory_backend.services;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateCategoryRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.CategoryResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemClass;
import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.DuplicateResourceException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.CategoryMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.CategoryRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemClassRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.CategorySpecifications;
import com.luckyprogrammer.dnd_inventory_backend.utils.PaginationUtils;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemRepository;
import java.util.List;

@Service
public class CategoryService {

    private static final String AUDIT_SERVICE = "CATEGORY";
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "enable");

    private final CategoryRepository categoryRepository;
    private final ItemClassRepository itemClassRepository;
    private final ItemRepository itemRepository;
    private final CategoryMapper categoryMapper;
    private final AuditLogService auditLogService;

    public CategoryService(
            CategoryRepository categoryRepository,
            ItemClassRepository itemClassRepository,
            ItemRepository itemRepository,
            CategoryMapper categoryMapper,
            AuditLogService auditLogService) {
        this.categoryRepository = categoryRepository;
        this.itemClassRepository = itemClassRepository;
        this.itemRepository = itemRepository;
        this.categoryMapper = categoryMapper;
        this.auditLogService = auditLogService;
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

        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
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

        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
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
        Category savedCategory = categoryRepository.save(category);

        auditLogService.record(
                AuditOperation.CREATE,
                AUDIT_SERVICE,
                savedCategory.getId(),
                "Categoría creada: '" + savedCategory.getName() + "'");

        return categoryMapper.toResponse(savedCategory);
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
        List<String> changes = categoryMapper.updateEntity(existing, request, newItemClass);
        if (changes.isEmpty()) {
            return categoryMapper.toResponse(existing);
        }

        Category savedCategory = categoryRepository.save(existing);

        auditLogService.record(
                AuditOperation.UPDATE,
                AUDIT_SERVICE,
                savedCategory.getId(),
                "Categoría actualizada: '" + savedCategory.getName()
                        + "' (campos: " + String.join(", ", changes) + ")");

        return categoryMapper.toResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse toggleCategory(Long id) {
        Category existing = findCategoryOrThrow(id);
        existing.setEnable(!existing.isEnable());
        Category savedCategory = categoryRepository.save(existing);

        String status = savedCategory.isEnable() ? "activada" : "desactivada";
        auditLogService.record(
                AuditOperation.TOGGLE,
                AUDIT_SERVICE,
                savedCategory.getId(),
                "Categoría " + status + ": '" + savedCategory.getName() + "' (enable=" + savedCategory.isEnable()
                        + ")");

        return categoryMapper.toResponse(savedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category existing = findCategoryOrThrow(id);

        long associatedItems = itemRepository.countByCategoryId(id);
        if (associatedItems > 0) {
            throw new InvalidOperationException(
                    "No se puede eliminar la categoría '" + existing.getName()
                            + "' porque tiene " + associatedItems
                            + " ítem(s) asociado(s). Desactívala en su lugar.");
        }

        String categoryName = existing.getName();
        categoryRepository.delete(existing);
        categoryRepository.flush();

        auditLogService.record(
                AuditOperation.DELETE,
                AUDIT_SERVICE,
                id,
                "Categoría eliminada: '" + categoryName + "'");
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", id));
    }

    private ItemClass findItemClassOrThrow(Long itemClassId) {
        return itemClassRepository.findById(itemClassId)
                .orElseThrow(() -> new ResourceNotFoundException("Clase de ítem", itemClassId));
    }

}