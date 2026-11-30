
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PaymentReceiptStatus;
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
public class PaymentReceiptResponseDTO {

    private Integer id;

    private Integer paymentId;

    private String receiptNumber;

    private LocalDateTime receiptDate;

    private BigDecimal amount;

    private String currency;

    private String paymentMethod;

    private Integer issuedBy;

    private String issuedByName;

    private PaymentReceiptStatus receiptStatus;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
