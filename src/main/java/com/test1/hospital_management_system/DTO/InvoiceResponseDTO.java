
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InvoiceStatus;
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
public class InvoiceResponseDTO {

    private Integer id;

    private Integer patientId;

    private String patientName;

    private String invoiceNumber;

    private LocalDateTime invoiceDate;

    private BigDecimal subtotal;

    private BigDecimal discountAmount;

    private BigDecimal taxAmount;

    private BigDecimal insuranceAmount;

    private BigDecimal totalAmount;

    private BigDecimal paidAmount;

    private BigDecimal remainingAmount;

    private InvoiceStatus status;

    private LocalDate dueDate;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
