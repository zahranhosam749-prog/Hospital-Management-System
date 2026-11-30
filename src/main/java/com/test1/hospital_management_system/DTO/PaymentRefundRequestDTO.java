
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.RefundMethod;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRefundRequestDTO {

    @NotNull(message = "Payment ID Is Required")
    @Positive(message = "Payment ID Must Be Positive")
    private Integer paymentId;

    @NotNull(message = "Amount Is Required")
    @DecimalMin(value = "0.01", message = "Refund Amount Must Be Greater Than Zero")
    private BigDecimal amount;

    @Size(max = 10, message = "Currency Must Not Exceed 10 Characters")
    private String currency = "EGP";

    @NotNull(message = "Refund Method Is Required")
    private RefundMethod refundMethod;

    @Size(max = 100, message = "Refund Reference Must Not Exceed 100 Characters")
    private String refundReference;

    @Size(max = 150, message = "Refund Transaction ID Must Not Exceed 150 Characters")
    private String refundTransactionId;

    @NotBlank(message = "Refund Reason Is Required")
    @Size(max = 500, message = "Refund Reason Must Not Exceed 500 Characters")
    private String refundReason;

    @Size(max = 100, message = "Payment Gateway Must Not Exceed 100 Characters")
    private String paymentGateway;

    @Size(max = 150, message = "Gateway Refund ID Must Not Exceed 150 Characters")
    private String gatewayRefundId;

    @Size(max = 150, message = "Bank Name Must Not Exceed 150 Characters")
    private String bankName;

    @Size(max = 150, message = "Bank Transaction ID Must Not Exceed 150 Characters")
    private String bankTransactionId;

    @Positive(message = "Processed By ID Must Be Positive")
    private Integer processedBy;

    @Size(max = 500, message = "Notes Must Not Exceed 500 Characters")
    private String notes;
}
