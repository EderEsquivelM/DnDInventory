package com.luckyprogrammer.dnd_inventory_backend.utils;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;

public final class PaginationUtils {

    public static final int DEFAULT_MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Set<String> allowedSortFields) {
        return buildPageable(page, size, sortBy, sortDir, allowedSortFields, DEFAULT_MAX_PAGE_SIZE);
    }

    public static Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Set<String> allowedSortFields,
            int maxPageSize) {

        if (page < 0) {
            throw new InvalidOperationException("El número de página no puede ser negativo.");
        }
        if (size < 1 || size > maxPageSize) {
            throw new InvalidOperationException("El tamaño de página debe estar entre 1 y " + maxPageSize + ".");
        }
        if (!allowedSortFields.contains(sortBy)) {
            throw new InvalidOperationException(
                    "Campo de ordenamiento inválido: '" + sortBy + "'. Permitidos: " + allowedSortFields);
        }

        Sort.Direction direction = parseSortDirection(sortDir);
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    private static Sort.Direction parseSortDirection(String sortDir) {
        if ("asc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.ASC;
        }
        if ("desc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.DESC;
        }
        throw new InvalidOperationException(
                "Dirección de ordenamiento inválida: '" + sortDir + "'. Usa 'asc' o 'desc'.");
    }
}