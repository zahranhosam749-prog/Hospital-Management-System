
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.LabRequestRequestDTO;
import com.test1.hospital_management_system.DTO.LabRequestResponseDTO;
import com.test1.hospital_management_system.Model.LabRequestStatus;
import com.test1.hospital_management_system.Service.LabRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab-requests")
@RequiredArgsConstructor
public class LabRequestController {

    private final LabRequestService labRequestService;

    // ADMIN or DOCTOR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabRequestResponseDTO> create(
            @Valid @RequestBody LabRequestRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(labRequestService.create(request));
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestResponseDTO>> findAll() {

        return ResponseEntity.ok(labRequestService.findAll());
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabRequestResponseDTO> findById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(labRequestService.findById(id));
    }

    // ADMIN, DOCTOR, NURSE or LAB_TECHNICIAN
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestResponseDTO>> findByPatientId(
            @PathVariable Integer patientId) {

        return ResponseEntity.ok(
                labRequestService.findByPatientId(patientId)
        );
    }

    // ADMIN or DOCTOR
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<LabRequestResponseDTO>> findByDoctorId(
            @PathVariable Integer doctorId) {

        return ResponseEntity.ok(
                labRequestService.findByDoctorId(doctorId)
        );
    }

    // ADMIN or LAB_TECHNICIAN
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<LabRequestResponseDTO>> findByStatus(
            @PathVariable LabRequestStatus status) {

        return ResponseEntity.ok(
                labRequestService.findByStatus(status)
        );
    }

    // ADMIN, DOCTOR or LAB_TECHNICIAN
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<LabRequestResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody LabRequestRequestDTO request) {

        return ResponseEntity.ok(
                labRequestService.update(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id) {

        labRequestService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
