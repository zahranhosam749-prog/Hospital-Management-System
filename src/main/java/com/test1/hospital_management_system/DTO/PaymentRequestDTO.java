
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.PaymentMethod;
import com.test1.hospital_management_system.Model.PaymentStatus;
import jakarta.validation.constraints.*;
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
public class PaymentRequestDTO {

    @NotNull(message = "Invoice ID is required")
    @Positive(message = "Invoice ID must be positive")
    private Integer invoiceId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @Size(max = 10, message = "Currency must not exceed 10 characters")
    private String currency = "EGP";

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private PaymentStatus paymentStatus;

    private LocalDateTime paymentDate;

    @Size(max = 100)
    private String referenceNumber;

    @Size(max = 150)
    private String transactionId;

    @Size(max = 100)
    private String authorizationCode;

    @Size(max = 100)
    private String paymentGateway;

    @Size(max = 150)
    private String gatewayTransactionId;

    private String gatewayResponse;

    @Size(max = 150)
    private String bankName;

    @Size(max = 150)
    private String bankTransactionId;

    @Size(max = 50)
    private String cardType;

    @Pattern(regexp = "\\d{4}", message = "Card last four must contain exactly 4 digits")
    private String cardLastFour;

    @Positive(message = "Cashier user ID must be positive")
    private Integer cashierUserId;

    @Size(max = 100)
    private String receiptNumber;

    @Size(max = 500)
    private String notes;
}
