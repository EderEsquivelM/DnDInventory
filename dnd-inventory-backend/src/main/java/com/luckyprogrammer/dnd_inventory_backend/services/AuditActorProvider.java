package com.luckyprogrammer.dnd_inventory_backend.services;

import java.util.Optional;

import com.luckyprogrammer.dnd_inventory_backend.entities.User;

public interface AuditActorProvider {

    Optional<User> getCurrentUser();
}