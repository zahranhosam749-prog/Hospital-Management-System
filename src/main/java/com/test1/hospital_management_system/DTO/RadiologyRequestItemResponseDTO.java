package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RadiologyRequestItemResponseDTO {

    private Integer id;
    private Integer radiologyRequestId;
    private Integer radiologyTestId;
}
