package com.luckyprogrammer.dnd_inventory_backend.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.luckyprogrammer.dnd_inventory_backend.entities.Item;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    @Override
    @EntityGraph(attributePaths = { "category", "category.itemClass" })
    Page<Item> findAll(Specification<Item> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = { "category", "category.itemClass" })
    Optional<Item> findById(Long id);

    @EntityGraph(attributePaths = { "category", "category.itemClass" })
    Optional<Item> findByIdAndEnableTrueAndCategoryEnableTrue(Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    long countByCategoryId(Long categoryId);
}