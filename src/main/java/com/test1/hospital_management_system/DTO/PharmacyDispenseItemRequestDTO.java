
package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PharmacyDispenseItemRequestDTO {

    @NotNull(message = "Prescription item ID is required")
    @Positive(message = "Prescription item ID must be positive")
    private Integer prescriptionItemId;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    @NotBlank(message = "Idempotency key is required")
    @Size(max = 88, message = "Idempotency key must not exceed 88 characters")
    private String idempotencyKey;
}
