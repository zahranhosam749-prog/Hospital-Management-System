
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuditLogResponseDTO {

    private Integer id;

    private Integer userId;

    private String action;

    private String entityType;

    private Integer entityId;

    private String oldValues;

    private String newValues;

    private String ipAddress;

    private String userAgent;

    private LocalDateTime createdAt;
}
