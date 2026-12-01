package com.luckyprogrammer.dnd_inventory_backend.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.luckyprogrammer.dnd_inventory_backend.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {

    @Override
    @EntityGraph(attributePaths = "itemClass")
    Optional<Category> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "itemClass")
    Page<Category> findAll(Specification<Category> spec, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @EntityGraph(attributePaths = "itemClass")
    Optional<Category> findByIdAndEnableTrue(Long id);
}