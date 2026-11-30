
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PatientInsuranceStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatientInsuranceRequestDTO {

    @NotNull(message = "Patient ID is required")
    @Positive(message = "Patient ID must be positive")
    private Integer patientId;

    @NotNull(message = "Insurance Company ID is required")
    @Positive(message = "Insurance Company ID must be positive")
    private Integer insuranceCompanyId;

    @NotBlank(message = "Policy number is required")
    @Size(max = 100, message = "Policy number must not exceed 100 characters")
    private String policyNumber;

    @Size(max = 100, message = "Member number must not exceed 100 characters")
    private String memberNumber;

    @NotNull(message = "Coverage percentage is required")
    @DecimalMin(value = "0.00", message = "Coverage percentage cannot be less than 0")
    @DecimalMax(value = "100.00", message = "Coverage percentage cannot exceed 100")
    private BigDecimal coveragePercentage;

    @DecimalMin(value = "0.00", message = "Coverage limit cannot be negative")
    private BigDecimal coverageLimit;

    @NotNull(message = "Deductible amount is required")
    @DecimalMin(value = "0.00", message = "Deductible amount cannot be negative")
    private BigDecimal deductibleAmount;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    private PatientInsuranceStatus status;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
