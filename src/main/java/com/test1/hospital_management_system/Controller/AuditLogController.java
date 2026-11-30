package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.AuditLogResponseDTO;
import com.test1.hospital_management_system.Service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    // Get all audit logs
    @GetMapping
    public ResponseEntity<List<AuditLogResponseDTO>> getAllAuditLogs() {
        return ResponseEntity.ok(
                auditLogService.getAllAuditLogs()
        );
    }

    // Get audit log by ID
    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponseDTO> getAuditLogById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogById(id)
        );
    }

    // Get audit logs by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AuditLogResponseDTO>> getAuditLogsByUserId(
            @PathVariable Integer userId) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsByUserId(userId)
        );
    }

    // Get audit logs by entity
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<AuditLogResponseDTO>> getAuditLogsByEntity(
            @PathVariable String entityType,
            @PathVariable Integer entityId) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsByEntity(entityType, entityId)
        );
    }
}