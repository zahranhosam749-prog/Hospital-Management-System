
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InsuranceClaimStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InsuranceClaimResponseDTO {

    private Integer id;

    private Integer invoiceId;

    private Integer patientInsuranceId;

    private String claimNumber;

    private LocalDateTime claimDate;

    private BigDecimal claimedAmount;

    private BigDecimal approvedAmount;

    private BigDecimal rejectedAmount;

    private BigDecimal paidAmount;

    private InsuranceClaimStatus status;

    private String rejectionReason;

    private LocalDateTime submissionDate;

    private LocalDateTime approvalDate;

    private LocalDateTime paymentDate;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
