package com.luckyprogrammer.dnd_inventory_backend.services;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.AuditLogResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.AuditLog;
import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.InvalidOperationException;
import com.luckyprogrammer.dnd_inventory_backend.exceptions.ResourceNotFoundException;
import com.luckyprogrammer.dnd_inventory_backend.mappers.AuditLogMapper;
import com.luckyprogrammer.dnd_inventory_backend.repositories.AuditLogRepository;
import com.luckyprogrammer.dnd_inventory_backend.specifications.AuditLogSpecifications;
import com.luckyprogrammer.dnd_inventory_backend.utils.PaginationUtils;

@Service
public class AuditLogService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "createdAt", "operation", "service", "resourceId");

    private final AuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;
    private final AuditActorProvider auditActorProvider;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            AuditLogMapper auditLogMapper,
            AuditActorProvider auditActorProvider) {
        this.auditLogRepository = auditLogRepository;
        this.auditLogMapper = auditLogMapper;
        this.auditActorProvider = auditActorProvider;
    }

    @Transactional
    public void record(AuditOperation operation, String service, Long resourceId, String details) {
        AuditLog log = new AuditLog();
        log.setUser(auditActorProvider.getCurrentUser().orElse(null));
        log.setOperation(operation);
        log.setService(service.trim().toUpperCase());
        log.setResourceId(resourceId);
        log.setDetails(details);

        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> searchAuditLogs(
            Long userId,
            String username,
            AuditOperation operation,
            String service,
            Long resourceId,
            LocalDateTime from,
            LocalDateTime to,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        validateDateRange(from, to);
        Pageable pageable = PaginationUtils.buildPageable(page, size, sortBy, sortDir, ALLOWED_SORT_FIELDS);
        Specification<AuditLog> spec = AuditLogSpecifications.withFilters(
                userId, username, operation, service, resourceId, from, to);

        return auditLogRepository.findAll(spec, pageable)
                .map(auditLogMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public AuditLogResponse getAuditLogById(Long id) {
        AuditLog log = auditLogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de auditoría", id));
        return auditLogMapper.toResponse(log);
    }

    private void validateDateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidOperationException("La fecha 'from' no puede ser posterior a 'to'.");
        }
    }

}