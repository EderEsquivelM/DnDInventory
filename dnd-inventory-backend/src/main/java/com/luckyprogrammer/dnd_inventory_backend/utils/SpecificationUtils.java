package com.luckyprogrammer.dnd_inventory_backend.utils;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

public final class SpecificationUtils {

    private SpecificationUtils() {
    }

    public static Predicate likeIgnoreCase(
            CriteriaBuilder cb,
            Expression<String> field,
            String rawValue) {
        String pattern = "%" + escapeLike(rawValue.trim().toLowerCase()) + "%";
        return cb.like(cb.lower(field), pattern, '\\');
    }

    public static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}