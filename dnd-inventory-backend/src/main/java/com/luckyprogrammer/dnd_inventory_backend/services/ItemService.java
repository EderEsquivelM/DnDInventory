package com.luckyprogrammer.dnd_inventory_backend.services;

import java.math.BigDecimal;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.DamageType;
import com.luckyprogrammer.dnd_inventory_backend.entities.Item;
import com.luckyprogrammer.dnd_inventory_backend.entities.ItemType;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.DuplicateResourceException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.ItemMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.CategoryRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.DamageTypeRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.ItemSpecifications;

@Service
public class ItemService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "price", "weight", "createdAt", "updatedAt");
    private static final int MAX_PAGE_SIZE = 100;

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final DamageTypeRepository damageTypeRepository;
    private final ItemMapper itemMapper;

    public ItemService(
            ItemRepository itemRepository,
            CategoryRepository categoryRepository,
            DamageTypeRepository damageTypeRepository,
            ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.damageTypeRepository = damageTypeRepository;
        this.itemMapper = itemMapper;
    }

    @Transactional(readOnly = true)
    public ItemResponse getPublicItemById(Long id) {
        Item item = itemRepository.findByIdAndEnableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ítem", id));
        return itemMapper.toResponse(item);
    }

    @Transactional(readOnly = true)
    public ItemResponse getAdminItemById(Long id) {
        Item item = findItemOrThrow(id);
        return itemMapper.toResponse(item);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> searchPublicItems(
            String name,
            Long minPrice,
            Long maxPrice,
            BigDecimal minWeight,
            BigDecimal maxWeight,
            Long categoryId,
            Long itemClassId,
            ItemType itemType,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        validateRanges(minPrice, maxPrice, minWeight, maxWeight);
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        Class<? extends Item> subtype = itemType != null ? itemType.getEntityClass() : null;

        return itemRepository.findAll(
                ItemSpecifications.withFilters(
                        true, name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, subtype),
                pageable)
                .map(itemMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> searchAdminItems(
            Boolean enable,
            String name,
            Long minPrice,
            Long maxPrice,
            BigDecimal minWeight,
            BigDecimal maxWeight,
            Long categoryId,
            Long itemClassId,
            ItemType itemType,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        validateRanges(minPrice, maxPrice, minWeight, maxWeight);
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        Class<? extends Item> subtype = itemType != null ? itemType.getEntityClass() : null;

        return itemRepository.findAll(
                ItemSpecifications.withFilters(
                        enable, name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, subtype),
                pageable)
                .map(itemMapper::toResponse);
    }

    @Transactional
    public ItemResponse createItem(CreateItemRequest request) {
        String normalizedName = request.name().trim();
        if (itemRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe un ítem con el nombre '" + normalizedName + "'.");
        }

        Category category = findCategoryOrThrow(request.categoryId());
        DamageType damageType = resolveDamageTypeForCreate(request);

        Item item = itemMapper.toEntity(request, category, damageType);
        return itemMapper.toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse updateItem(Long id, UpdateItemRequest request) {
        Item existing = findItemOrThrow(id);

        if (request.name() != null) {
            String normalizedName = request.name().trim();
            if (itemRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
                throw new DuplicateResourceException("Ya existe un ítem con el nombre '" + normalizedName + "'.");
            }
        }

        Category newCategory = request.categoryId() != null
                ? findCategoryOrThrow(request.categoryId())
                : null;
        DamageType newDamageType = resolveDamageTypeForUpdate(request);

        itemMapper.updateEntity(existing, request, newCategory, newDamageType);
        return itemMapper.toResponse(itemRepository.save(existing));
    }

    @Transactional
    public ItemResponse toggleItem(Long id) {
        Item existing = findItemOrThrow(id);
        existing.setEnable(!existing.isEnable());
        return itemMapper.toResponse(itemRepository.save(existing));
    }

    @Transactional
    public void deleteItem(Long id) {
        Item existing = findItemOrThrow(id);
        itemRepository.delete(existing);
    }

    private Item findItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ítem", id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", categoryId));
    }

    private DamageType resolveDamageTypeForCreate(CreateItemRequest request) {
        if (request instanceof CreateItemRequest.Weapon weaponReq && weaponReq.damageTypeId() != null) {
            return findDamageTypeOrThrow(weaponReq.damageTypeId());
        }
        return null;
    }

    private DamageType resolveDamageTypeForUpdate(UpdateItemRequest request) {
        if (request instanceof UpdateItemRequest.Weapon weaponReq && weaponReq.damageTypeId() != null) {
            return findDamageTypeOrThrow(weaponReq.damageTypeId());
        }
        return null;
    }

    private DamageType findDamageTypeOrThrow(Long damageTypeId) {
        return damageTypeRepository.findById(damageTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de daño", damageTypeId));
    }

    private void validateRanges(Long minPrice, Long maxPrice, BigDecimal minWeight, BigDecimal maxWeight) {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new InvalidOperationException("El precio mínimo no puede ser mayor que el precio máximo.");
        }
        if (minWeight != null && maxWeight != null && minWeight.compareTo(maxWeight) > 0) {
            throw new InvalidOperationException("El peso mínimo no puede ser mayor que el peso máximo.");
        }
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