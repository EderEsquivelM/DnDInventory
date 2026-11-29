package com.luckyprogrammer.dnd_inventory_backend.specifications;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.luckyprogrammer.dnd_inventory_backend.entities.Category;

import jakarta.persistence.criteria.Predicate;

public final class CategorySpecifications {

    private CategorySpecifications() {
    }

    public static Specification<Category> withFilters(String name, Boolean enable, Long itemClassId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                String pattern = "%" + escapeLike(name.trim().toLowerCase()) + "%";
                predicates.add(cb.like(cb.lower(root.get("name")), pattern, '\\'));
            }
            if (enable != null) {
                predicates.add(cb.equal(root.get("enable"), enable));
            }
            if (itemClassId != null) {
                predicates.add(cb.equal(root.get("itemClass").get("id"), itemClassId));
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