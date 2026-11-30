
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.RefundMethod;
import com.test1.hospital_management_system.Model.RefundStatus;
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
public class PaymentRefundResponseDTO {

    private Integer id;

    private Integer paymentId;

    private BigDecimal amount;

    private String currency;

    private RefundMethod refundMethod;

    private RefundStatus refundStatus;

    private LocalDateTime refundDate;

    private String refundReference;

    private String refundTransactionId;

    private String refundReason;

    private String paymentGateway;

    private String gatewayRefundId;

    private String bankName;

    private String bankTransactionId;

    private Integer processedBy;

    private String processedByName;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
