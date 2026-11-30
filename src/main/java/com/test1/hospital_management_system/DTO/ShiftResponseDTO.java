package com.test1.hospital_management_system.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ShiftResponseDTO {

    private Integer id;

    private String name;

    private LocalTime startTime;

    private LocalTime endTime;

    private LocalDate shiftDate;

    private Integer departmentId;

    private String departmentName;
}