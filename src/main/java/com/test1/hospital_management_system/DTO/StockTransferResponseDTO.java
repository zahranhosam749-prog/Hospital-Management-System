
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.StockTransferStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class StockTransferResponseDTO {

    private Integer id;

    private String transferNumber;

    private Integer sourceWarehouseId;
    private String sourceWarehouseName;

    private Integer destinationWarehouseId;
    private String destinationWarehouseName;

    private LocalDateTime transferDate;

    private StockTransferStatus status;

    private Integer requestedById;
    private String requestedByName;

    private Integer approvedById;
    private String approvedByName;

    private Integer receivedById;
    private String receivedByName;

    private LocalDateTime receivedDate;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
