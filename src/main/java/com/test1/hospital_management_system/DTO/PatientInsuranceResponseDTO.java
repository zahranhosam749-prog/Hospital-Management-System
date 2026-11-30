
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PatientInsuranceStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatientInsuranceResponseDTO {

    private Integer id;

    private Integer patientId;
    private String patientName;

    private Integer insuranceCompanyId;
    private String insuranceCompanyName;

    private String policyNumber;
    private String memberNumber;

    private BigDecimal coveragePercentage;
    private BigDecimal coverageLimit;
    private BigDecimal deductibleAmount;

    private LocalDate startDate;
    private LocalDate endDate;

    private PatientInsuranceStatus status;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
