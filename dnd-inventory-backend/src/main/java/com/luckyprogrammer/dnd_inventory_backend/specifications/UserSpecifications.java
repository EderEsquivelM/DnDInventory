package com.luckyprogrammer.dnd_inventory_backend.specifications;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.luckyprogrammer.dnd_inventory_backend.entities.User;
import com.luckyprogrammer.dnd_inventory_backend.enums.Role;
import com.luckyprogrammer.dnd_inventory_backend.utils.SpecificationUtils;

import jakarta.persistence.criteria.Predicate;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> withFilters(String username, Role role, Boolean enable) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (username != null && !username.isBlank()) {
                predicates.add(SpecificationUtils.likeIgnoreCase(cb, root.get("username"), username));
            }

            if (role != null) {
                predicates.add(cb.equal(root.get("role"), role));
            }

            if (enable != null) {
                predicates.add(cb.equal(root.get("enable"), enable));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

}