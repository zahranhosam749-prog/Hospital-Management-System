package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.DepartmentRequestDTO;
import com.test1.hospital_management_system.DTO.DepartmentResponseDTO;
import com.test1.hospital_management_system.Service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DepartmentResponseDTO create(
            @Valid @RequestBody DepartmentRequestDTO departmentRequestDTO) {
        return departmentService.create(departmentRequestDTO);
    }

    // Any authenticated user
    @GetMapping("/{id}")
    public DepartmentResponseDTO getById(@PathVariable Integer id) {
        return departmentService.getById(id);
    }

    // Any authenticated user
    @GetMapping
    public List<DepartmentResponseDTO> getAll() {
        return departmentService.getAll();
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DepartmentResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody DepartmentRequestDTO departmentRequestDTO) {
        return departmentService.update(id, departmentRequestDTO);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) {
        departmentService.delete(id);
    }
}