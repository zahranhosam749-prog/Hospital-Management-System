
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.WarehouseStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WarehouseResponseDTO {

    private Integer id;

    private String name;

    private String location;

    private Integer managerUserId;

    private String managerName;

    private WarehouseStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
