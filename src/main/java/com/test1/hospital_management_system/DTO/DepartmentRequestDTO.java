package com.test1.hospital_management_system.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor

public class DepartmentRequestDTO {
    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

}
