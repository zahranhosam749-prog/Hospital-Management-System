package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.StaffType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffShiftRequestDTO {

    @NotNull(message = "Shift ID is required")
    @Positive(message = "Shift ID must be positive")
    private Integer shiftId;

    @NotNull(message = "Staff type is required")
    private StaffType staffType;

    @NotNull(message = "Staff ID is required")
    @Positive(message = "Staff ID must be positive")
    private Integer staffId;

    @Size(max = 100, message = "Role cannot exceed 100 characters")
    private String roleInShift;
}