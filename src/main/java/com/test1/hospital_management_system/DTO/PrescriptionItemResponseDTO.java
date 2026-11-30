
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionItemResponseDTO {

    private Integer id;

    private Integer prescriptionId;

    private Integer medicineId;

    private String dosage;

    private String frequency;

    private String duration;

    private Integer quantity;
}
