
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DischargeResponseDTO {

    private Integer id;

    private Integer admissionId;

    private LocalDateTime dischargeDate;

    private String dischargeReason;

    private String conditionAtDischarge;

    private String notes;
}
