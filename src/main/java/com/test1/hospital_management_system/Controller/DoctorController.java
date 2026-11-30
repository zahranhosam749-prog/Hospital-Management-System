package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.DoctorRequestDTO;
import com.test1.hospital_management_system.DTO.DoctorResponseDTO;
import com.test1.hospital_management_system.Service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorResponseDTO create(
            @Valid @RequestBody DoctorRequestDTO request) {
        return doctorService.create(request);
    }

    // Any authenticated user
    @GetMapping("/{id}")
    public DoctorResponseDTO getById(@PathVariable Integer id) {
        return doctorService.getById(id);
    }

    // Any authenticated user
    @GetMapping
    public List<DoctorResponseDTO> getAllDoctors() {
        return doctorService.getAll();
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody DoctorRequestDTO request) {
        return doctorService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        doctorService.delete(id);
    }
}