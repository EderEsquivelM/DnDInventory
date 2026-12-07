package com.luckyprogrammer.dnd_inventory_backend.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.request.CreateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.request.UpdateItemRequest;
import com.luckyprogrammer.dnd_inventory_backend.dtos.response.ItemResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.Armor;
import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.DamageType;
import com.luckyprogrammer.dnd_inventory_backend.entities.Item;
import com.luckyprogrammer.dnd_inventory_backend.entities.TravelOption;
import com.luckyprogrammer.dnd_inventory_backend.entities.Weapon;
import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;
import com.luckyprogrammer.dnd_inventory_backend.enums.ItemType;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.DuplicateResourceException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.ItemMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.CategoryRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.DamageTypeRepository;
import com.luckyprogrammer.dnd_inventory_backend.repositories.ItemRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.ItemSpecifications;
import com.luckyprogrammer.dnd_inventory_backend.utils.PaginationUtils;

@Service
public class ItemService {

    private static final String AUDIT_SERVICE = "ITEM";
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "price", "weight", "enable");

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final DamageTypeRepository damageTypeRepository;
    private final ItemMapper itemMapper;
    private final AuditLogService auditLogService;

    public ItemService(
            ItemRepository itemRepository,
            CategoryRepository categoryRepository,
            DamageTypeRepository damageTypeRepository,
            ItemMapper itemMapper,
            AuditLogService auditLogService) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.damageTypeRepository = damageTypeRepository;
        this.itemMapper = itemMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public ItemResponse getPublicItemById(Long id) {
        Item item = itemRepository.findByIdAndEnableTrueAndCategoryEnableTrue(id)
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
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
        Class<? extends Item> subtype = resolveEntityClass(itemType);

        return itemRepository.findAll(
                ItemSpecifications.withFilters(
                        true, true, name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, subtype),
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
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
        Class<? extends Item> subtype = resolveEntityClass(itemType);

        return itemRepository.findAll(
                ItemSpecifications.withFilters(
                        enable, null, name, minPrice, maxPrice, minWeight, maxWeight, categoryId, itemClassId, subtype),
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
        Item savedItem = itemRepository.save(item);

        auditLogService.record(
                AuditOperation.CREATE,
                AUDIT_SERVICE,
                savedItem.getId(),
                "Ítem creado: '" + savedItem.getName() + "'");

        return itemMapper.toResponse(savedItem);
    }

    @Transactional
    public ItemResponse updateItem(Long id, UpdateItemRequest request) {
        Item existing = findItemOrThrow(id);
        validateSubtypeCompatibility(existing, request);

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

        List<String> changes = itemMapper.updateEntity(existing, request, newCategory, newDamageType);
        if (changes.isEmpty()) {
            return itemMapper.toResponse(existing);
        }

        Item savedItem = itemRepository.save(existing);

        auditLogService.record(
                AuditOperation.UPDATE,
                AUDIT_SERVICE,
                savedItem.getId(),
                "Ítem actualizado: '" + savedItem.getName()
                        + "' (campos: " + String.join(", ", changes) + ")");

        return itemMapper.toResponse(savedItem);
    }

    @Transactional
    public ItemResponse toggleItem(Long id) {
        Item existing = findItemOrThrow(id);
        existing.setEnable(!existing.isEnable());
        Item savedItem = itemRepository.save(existing);

        String status = savedItem.isEnable() ? "activado" : "desactivado";
        auditLogService.record(
                AuditOperation.TOGGLE,
                AUDIT_SERVICE,
                savedItem.getId(),
                "Ítem " + status + ": '" + savedItem.getName() + "' (enable=" + savedItem.isEnable() + ")");

        return itemMapper.toResponse(savedItem);
    }

    @Transactional
    public void deleteItem(Long id) {
        Item existing = findItemOrThrow(id);

        String itemName = existing.getName();
        itemRepository.delete(existing);
        itemRepository.flush();

        auditLogService.record(
                AuditOperation.DELETE,
                AUDIT_SERVICE,
                id,
                "Ítem eliminado: '" + itemName + "'");
    }

    private void validateSubtypeCompatibility(Item existing, UpdateItemRequest request) {
        Class<?> actualClass = Hibernate.getClass(existing);
        Class<? extends Item> requestedClass = resolveEntityClass(request.targetType());

        if (!actualClass.equals(requestedClass)) {
            throw new InvalidOperationException(
                    "No se puede actualizar el ítem #" + existing.getId()
                            + " con tipo '" + requestedClass.getSimpleName()
                            + "' porque está registrado como '" + actualClass.getSimpleName() + "'.");
        }
    }

    private Class<? extends Item> resolveEntityClass(ItemType itemType) {
        if (itemType == null) {
            return null;
        }
        return switch (itemType) {
            case GENERAL -> Item.class;
            case WEAPON -> Weapon.class;
            case ARMOR -> Armor.class;
            case TRAVEL_OPTION -> TravelOption.class;
        };
    }

    private DamageType resolveDamageTypeForCreate(CreateItemRequest request) {
        if (request instanceof CreateItemRequest.Weapon weaponRequest && weaponRequest.damageTypeId() != null) {
            return findDamageTypeOrThrow(weaponRequest.damageTypeId());
        }
        return null;
    }

    private DamageType resolveDamageTypeForUpdate(UpdateItemRequest request) {
        if (request instanceof UpdateItemRequest.Weapon weaponRequest && weaponRequest.damageTypeId() != null) {
            return findDamageTypeOrThrow(weaponRequest.damageTypeId());
        }
        return null;
    }

    private void validateRanges(Long minPrice, Long maxPrice, BigDecimal minWeight, BigDecimal maxWeight) {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new InvalidOperationException("El precio mínimo no puede ser mayor al precio máximo.");
        }
        if (minWeight != null && maxWeight != null && minWeight.compareTo(maxWeight) > 0) {
            throw new InvalidOperationException("El peso mínimo no puede ser mayor al peso máximo.");
        }
    }

    private Item findItemOrThrow(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ítem", id));
    }

    private Category findCategoryOrThrow(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", categoryId));
    }

    private DamageType findDamageTypeOrThrow(Long damageTypeId) {
        return damageTypeRepository.findById(damageTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de daño", damageTypeId));
    }
}