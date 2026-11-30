package com.test1.hospital_management_system.DTO;

import com.test1.hospital_management_system.Model.SupplierStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SupplierResponseDTO {

    private Integer id;

    private String name;

    private String contactPerson;

    private String phone;

    private String email;

    private String address;

    private String taxNumber;

    private SupplierStatus status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}