package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.StaffType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class StaffShiftResponseDTO {

    private Integer id;

    private Integer shiftId;
    private String shiftName;
    private LocalDate shiftDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private StaffType staffType;
    private Integer staffId;
    private String staffName;

    private String roleInShift;
}