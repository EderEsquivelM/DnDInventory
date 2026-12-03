package com.luckyprogrammer.dnd_inventory_backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luckyprogrammer.dnd_inventory_backend.entities.DamageType;

public interface DamageTypeRepository extends JpaRepository<DamageType, Long> {

    List<DamageType> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}