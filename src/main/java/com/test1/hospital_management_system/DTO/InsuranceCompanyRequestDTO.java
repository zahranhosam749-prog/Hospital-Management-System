
package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.InsuranceCompanyStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InsuranceCompanyRequestDTO {

    @NotBlank(message = "Insurance company name is required")
    @Size(max = 150, message = "Name must not exceed 150 characters")
    private String name;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    @Email(message = "Invalid email format")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @Size(max = 100, message = "Contact person must not exceed 100 characters")
    private String contactPerson;

    private InsuranceCompanyStatus status;
}
