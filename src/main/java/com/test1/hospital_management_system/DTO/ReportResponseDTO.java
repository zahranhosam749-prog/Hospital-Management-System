package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.ReportFileFormat;
import com.test1.hospital_management_system.Model.ReportStatus;
import com.test1.hospital_management_system.Model.ReportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ReportResponseDTO {

    private Integer id;

    private String reportName;

    private ReportType reportType;

    private Integer generatedById;

    private String generatedByName;

    private LocalDateTime generatedAt;

    private LocalDate startDate;

    private LocalDate endDate;

    private String filePath;

    private ReportFileFormat fileFormat;

    private ReportStatus status;

    private String notes;
}