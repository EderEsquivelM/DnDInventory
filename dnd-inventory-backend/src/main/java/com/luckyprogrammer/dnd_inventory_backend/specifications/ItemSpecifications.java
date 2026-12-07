package com.luckyprogrammer.dnd_inventory_backend.specifications;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.luckyprogrammer.dnd_inventory_backend.entities.Category;
import com.luckyprogrammer.dnd_inventory_backend.entities.Item;
import com.luckyprogrammer.dnd_inventory_backend.utils.SpecificationUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public final class ItemSpecifications {

    private ItemSpecifications() {
    }

    public static Specification<Item> withFilters(
            Boolean enable,
            Boolean categoryEnable,
            String name,
            Long minPrice,
            Long maxPrice,
            BigDecimal minWeight,
            BigDecimal maxWeight,
            Long categoryId,
            Long itemClassId,
            Class<? extends Item> subtype) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (enable != null) {
                predicates.add(cb.equal(root.get("enable"), enable));
            }

            if (categoryEnable != null || categoryId != null || itemClassId != null) {
                Join<Item, Category> categoryJoin = root.join("category", JoinType.INNER);

                if (categoryEnable != null) {
                    predicates.add(cb.equal(categoryJoin.get("enable"), categoryEnable));
                }
                if (categoryId != null) {
                    predicates.add(cb.equal(categoryJoin.get("id"), categoryId));
                }
                if (itemClassId != null) {
                    predicates.add(cb.equal(categoryJoin.get("itemClass").get("id"), itemClassId));
                }
            }

            if (name != null && !name.isBlank()) {
                predicates.add(SpecificationUtils.likeIgnoreCase(cb, root.get("name"), name));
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

            if (subtype != null) {
                predicates.add(cb.equal(root.type(), subtype));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}