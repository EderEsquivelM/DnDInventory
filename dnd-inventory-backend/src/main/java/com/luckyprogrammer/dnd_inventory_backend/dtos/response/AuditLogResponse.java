package com.luckyprogrammer.dnd_inventory_backend.dtos.response;

import java.time.LocalDateTime;

import com.luckyprogrammer.dnd_inventory_backend.enums.AuditOperation;

public record AuditLogResponse(
        Long id,
        AuditUserSummary user,
        AuditOperation operation,
        String service,
        Long resourceId,
        String details,
        LocalDateTime createdAt) {

    public record AuditUserSummary(Long id, String username) {
    }
}