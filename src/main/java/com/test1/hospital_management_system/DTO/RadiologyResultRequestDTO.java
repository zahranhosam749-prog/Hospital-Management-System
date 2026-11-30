
package com.test1.hospital_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RadiologyResultRequestDTO {

    private Integer radiologyRequestItemId;
    private String report;
    private String imageUrl;
    private String notes;
}

