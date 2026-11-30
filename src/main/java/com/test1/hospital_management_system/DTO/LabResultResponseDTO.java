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
public class LabResultResponseDTO {

    private Integer id;
    private Integer labRequestItemId;
    private String resultValue;
    private String referenceRange;
    private LocalDateTime resultDate;
    private String notes;
}
