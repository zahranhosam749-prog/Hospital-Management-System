package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Report;
import com.test1.hospital_management_system.Model.ReportStatus;
import com.test1.hospital_management_system.Model.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Integer> {

    List<Report> findByReportType(ReportType reportType);

    List<Report> findByStatus(ReportStatus status);

    List<Report> findByGeneratedById(Integer userId);

    List<Report> findByReportTypeAndStatus(
            ReportType reportType,
            ReportStatus status
    );

    List<Report> findByGeneratedAtBetween(
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}