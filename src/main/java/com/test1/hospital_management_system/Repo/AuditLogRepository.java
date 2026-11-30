
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {

    List<AuditLog> findByUserId(Integer userId);

    List<AuditLog> findByEntityTypeAndEntityId(String entityType, Integer entityId);
}
