
package com.test1.hospital_management_system.DTO;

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
public class PaymentReceiptRequestDTO {

    @NotNull(message = "Payment ID Is Required")
    @Positive(message = "Payment ID Must Be Positive")
    private Integer paymentId;

    @NotBlank(message = "Receipt Number Is Required")
    @Size(max = 100, message = "Receipt Number Must Not Exceed 100 Characters")
    private String receiptNumber;

    @NotNull(message = "Amount Is Required")
    @DecimalMin(value = "0.01", message = "Amount Must Be Greater Than Zero")
    private BigDecimal amount;

    @Size(max = 10, message = "Currency Must Not Exceed 10 Characters")
    private String currency = "EGP";

    @NotBlank(message = "Payment Method Is Required")
    @Size(max = 50, message = "Payment Method Must Not Exceed 50 Characters")
    private String paymentMethod;

    @Positive(message = "Issued By ID Must Be Positive")
    private Integer issuedBy;

    @Size(max = 500, message = "Notes Must Not Exceed 500 Characters")
    private String notes;
}
