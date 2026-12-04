package com.luckyprogrammer.dnd_inventory_backend.specifications;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.luckyprogrammer.dnd_inventory_backend.entities.AuditLog;
import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;
import com.luckyprogrammer.dnd_inventory_backend.utils.SpecificationUtils;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public final class AuditLogSpecifications {

    private AuditLogSpecifications() {
    }

    public static Specification<AuditLog> withFilters(
            Long userId,
            String username,
            AuditOperation operation,
            String service,
            Long resourceId,
            LocalDateTime from,
            LocalDateTime to) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }

            if (username != null && !username.isBlank()) {
                predicates.add(SpecificationUtils.likeIgnoreCase(
                        cb, root.join("user", JoinType.INNER).get("username"), username));
            }

            if (operation != null) {
                predicates.add(cb.equal(root.get("operation"), operation));
            }

            if (service != null && !service.isBlank()) {
                predicates.add(cb.equal(
                        cb.upper(root.get("service")),
                        service.trim().toUpperCase()));
            }

            if (resourceId != null) {
                predicates.add(cb.equal(root.get("resourceId"), resourceId));
            }

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}