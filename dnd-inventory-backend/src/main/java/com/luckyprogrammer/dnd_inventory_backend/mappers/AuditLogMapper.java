package com.luckyprogrammer.dnd_inventory_backend.mappers;

import org.springframework.stereotype.Component;

import com.luckyprogrammer.dnd_inventory_backend.dtos.response.AuditLogResponse;
import com.luckyprogrammer.dnd_inventory_backend.entities.AuditLog;

@Component
public class AuditLogMapper {

    public AuditLogResponse toResponse(AuditLog auditLog) {
        AuditLogResponse.AuditUserSummary userSummary = auditLog.getUser() != null
                ? new AuditLogResponse.AuditUserSummary(
                        auditLog.getUser().getId(),
                        auditLog.getUser().getUsername())
                : null;

        return new AuditLogResponse(
                auditLog.getId(),
                userSummary,
                auditLog.getOperation(),
                auditLog.getService(),
                auditLog.getResourceId(),
                auditLog.getDetails(),
                auditLog.getCreatedAt());
    }
}