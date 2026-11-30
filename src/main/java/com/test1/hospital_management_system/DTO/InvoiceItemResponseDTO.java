
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InvoiceItemType;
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
public class InvoiceItemResponseDTO {

    private Integer id;

    private Integer invoiceId;

    private InvoiceItemType itemType;

    private String description;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal discountAmount;

    private BigDecimal taxAmount;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;
}
