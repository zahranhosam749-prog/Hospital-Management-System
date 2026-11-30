package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.MedicalRecordRequestDTO;
import com.test1.hospital_management_system.DTO.MedicalRecordResponseDTO;
import com.test1.hospital_management_system.Service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    // ADMIN or DOCTOR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecordResponseDTO create(
            @Valid @RequestBody MedicalRecordRequestDTO request) {
        return medicalRecordService.create(request);
    }

    // ADMIN, DOCTOR or NURSE
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public MedicalRecordResponseDTO getById(@PathVariable Integer id) {
        return medicalRecordService.getById(id);
    }

    // ADMIN, DOCTOR or NURSE
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public List<MedicalRecordResponseDTO> getAll() {
        return medicalRecordService.getAll();
    }

    // ADMIN, DOCTOR or NURSE
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public List<MedicalRecordResponseDTO> getByPatientId(
            @PathVariable Integer patientId) {
        return medicalRecordService.getByPatientId(patientId);
    }

    // ADMIN or DOCTOR
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public List<MedicalRecordResponseDTO> getByDoctorId(
            @PathVariable Integer doctorId) {
        return medicalRecordService.getByDoctorId(doctorId);
    }

    // ADMIN or DOCTOR
    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public List<MedicalRecordResponseDTO> getByAppointmentId(
            @PathVariable Integer appointmentId) {
        return medicalRecordService.getByAppointmentId(appointmentId);
    }

    // ADMIN or DOCTOR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public MedicalRecordResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody MedicalRecordRequestDTO request) {
        return medicalRecordService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        medicalRecordService.delete(id);
    }
}