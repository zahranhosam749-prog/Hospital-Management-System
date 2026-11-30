
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InvoiceStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceRequestDTO {

    private Integer patientId;

    private String invoiceNumber;

    private LocalDateTime invoiceDate;

    private InvoiceStatus status;

    private LocalDate dueDate;

    private String notes;
}
