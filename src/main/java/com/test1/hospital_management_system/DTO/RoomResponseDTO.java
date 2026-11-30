
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.RoomStatus;
import com.test1.hospital_management_system.Model.RoomType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RoomResponseDTO {

    private Integer id;
    private String roomNumber;
    private RoomType roomType;
    private Integer departmentId;
    private RoomStatus status;
}

