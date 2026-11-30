
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.MedicineRequestDTO;
import com.test1.hospital_management_system.DTO.MedicineResponseDTO;
import com.test1.hospital_management_system.Service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicines")
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;

    // ADMIN or PHARMACIST
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public MedicineResponseDTO create(
            @Valid @RequestBody MedicineRequestDTO request) {

        return medicineService.create(request);
    }

    // Any authenticated user
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public MedicineResponseDTO getById(@PathVariable Integer id) {

        return medicineService.getById(id);
    }

    // Any authenticated user
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<MedicineResponseDTO> getAll() {

        return medicineService.getAll();
    }

    // ADMIN or PHARMACIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public MedicineResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody MedicineRequestDTO request) {

        return medicineService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Integer id) {

        medicineService.delete(id);
    }
}
