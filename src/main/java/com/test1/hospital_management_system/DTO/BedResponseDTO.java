package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.BedStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BedResponseDTO {

    private Integer id;
    private String bedNumber;
    private Integer roomId;
    private BedStatus status;
}
