package com.luckyprogrammer.dnd_inventory_backend.specifications;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.luckyprogrammer.dnd_inventory_backend.entities.Item;

import jakarta.persistence.criteria.Predicate;

public final class ItemSpecifications {

    private ItemSpecifications() {
    }

    public static Specification<Item> withFilters(
            Boolean enable,
            String name,
            Long minPrice,
            Long maxPrice,
            BigDecimal minWeight,
            BigDecimal maxWeight,
            Long categoryId,
            Long itemClassId,
            Class<? extends Item> itemSubtype) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (enable != null) {
                predicates.add(cb.equal(root.get("enable"), enable));
            }
            if (name != null && !name.isBlank()) {
                String pattern = "%" + escapeLike(name.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern, '\\'));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (minWeight != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("weight"), minWeight));
            }
            if (maxWeight != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("weight"), maxWeight));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (itemClassId != null) {
                predicates.add(cb.equal(root.get("category").get("itemClass").get("id"), itemClassId));
            }
            if (itemSubtype != null) {
                predicates.add(cb.equal(root.type(), itemSubtype));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}