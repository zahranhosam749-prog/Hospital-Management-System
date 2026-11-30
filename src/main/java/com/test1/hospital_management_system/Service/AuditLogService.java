
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.AuditLogResponseDTO;
import com.test1.hospital_management_system.Model.AuditLog;
import com.test1.hospital_management_system.Repo.AuditLogRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    // Get all audit logs
    @Transactional(readOnly = true)
    public List<AuditLogResponseDTO> getAllAuditLogs() {
        return auditLogRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get audit log by ID
    @Transactional(readOnly = true)
    public AuditLogResponseDTO getAuditLogById(Integer id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Audit Log Not Found"));

        return mapToResponse(auditLog);
    }

    // Get audit logs by user ID
    @Transactional(readOnly = true)
    public List<AuditLogResponseDTO> getAuditLogsByUserId(Integer userId) {
        return auditLogRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get audit logs by entity
    @Transactional(readOnly = true)
    public List<AuditLogResponseDTO> getAuditLogsByEntity(
            String entityType, Integer entityId) {

        return auditLogRepository
                .findByEntityTypeAndEntityId(entityType, entityId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Save audit log internally
    public AuditLog saveAuditLog(AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }

    // Convert Entity to DTO
    private AuditLogResponseDTO mapToResponse(AuditLog auditLog) {
        return new AuditLogResponseDTO(
                auditLog.getId(),
                auditLog.getUserId(),
                auditLog.getAction(),
                auditLog.getEntityType(),
                auditLog.getEntityId(),
                auditLog.getOldValues(),
                auditLog.getNewValues(),
                auditLog.getIpAddress(),
                auditLog.getUserAgent(),
                auditLog.getCreatedAt()
        );
    }
}
