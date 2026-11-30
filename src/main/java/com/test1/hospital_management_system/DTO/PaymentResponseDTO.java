
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PaymentMethod;
import com.test1.hospital_management_system.Model.PaymentStatus;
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
public class PaymentResponseDTO {

    private Integer id;

    private Integer invoiceId;

    private BigDecimal amount;
    private String currency;

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;

    private LocalDateTime paymentDate;

    private String referenceNumber;
    private String transactionId;
    private String authorizationCode;

    private String paymentGateway;
    private String gatewayTransactionId;
    private String gatewayResponse;

    private String bankName;
    private String bankTransactionId;

    private String cardType;
    private String cardLastFour;

    private Integer cashierUserId;
    private String cashierName;

    private String receiptNumber;
    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
