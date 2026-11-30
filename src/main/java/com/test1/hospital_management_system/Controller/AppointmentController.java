package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.AppointmentRequestDTO;
import com.test1.hospital_management_system.DTO.AppointmentResponseDTO;
import com.test1.hospital_management_system.Service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // ADMIN, RECEPTIONIST or PATIENT
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'PATIENT')")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponseDTO create(
            @Valid @RequestBody AppointmentRequestDTO request) {
        return appointmentService.create(request);
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public AppointmentResponseDTO getById(@PathVariable Integer id) {
        return appointmentService.getById(id);
    }

    // ADMIN, DOCTOR, NURSE or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST')")
    public List<AppointmentResponseDTO> getAll() {
        return appointmentService.getAll();
    }

    // ADMIN, DOCTOR or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'RECEPTIONIST')")
    public AppointmentResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody AppointmentRequestDTO request) {
        return appointmentService.update(id, request);
    }

    // ADMIN or RECEPTIONIST
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        appointmentService.delete(id);
    }
}