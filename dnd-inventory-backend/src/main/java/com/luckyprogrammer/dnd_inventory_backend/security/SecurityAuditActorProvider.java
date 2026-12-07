package com.luckyprogrammer.dnd_inventory_backend.security;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.entities.User;
import com.luckyprogrammer.dnd_inventory_backend.repositories.UserRepository;
import com.luckyprogrammer.dnd_inventory_backend.services.AuditActorProvider;

@Component
public class SecurityAuditActorProvider implements AuditActorProvider {

    private final UserRepository userRepository;

    public SecurityAuditActorProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        if (authentication.getPrincipal() instanceof SecurityUser securityUser) {
            return Optional.of(userRepository.getReferenceById(securityUser.getId()));
        }

        return Optional.empty();
    }
}