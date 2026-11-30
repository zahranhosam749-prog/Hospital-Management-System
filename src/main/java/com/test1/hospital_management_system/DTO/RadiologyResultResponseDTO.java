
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
public class RadiologyResultResponseDTO {

    private Integer id;
    private Integer radiologyRequestItemId;
    private String report;
    private String imageUrl;
    private LocalDateTime resultDate;
    private String notes;
}

