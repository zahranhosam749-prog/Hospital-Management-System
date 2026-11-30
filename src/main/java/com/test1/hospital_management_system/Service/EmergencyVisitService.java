
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.EmergencyVisitRequestDTO;
import com.test1.hospital_management_system.DTO.EmergencyVisitResponseDTO;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.EmergencyVisit;
import com.test1.hospital_management_system.Model.EmergencyVisitStatus;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.EmergencyVisitRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmergencyVisitService {

    private final EmergencyVisitRepository emergencyVisitRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public EmergencyVisitResponseDTO create(EmergencyVisitRequestDTO request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found!"
                ));

        Doctor doctor = null;

        if (request.getDoctorId() != null) {
            doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Doctor not found!"
                    ));
        }

        EmergencyVisit emergencyVisit = new EmergencyVisit();

        emergencyVisit.setPatient(patient);
        emergencyVisit.setDoctor(doctor);

        emergencyVisit.setArrivalTime(
                request.getArrivalTime() != null
                        ? request.getArrivalTime()
                        : LocalDateTime.now()
        );

        emergencyVisit.setTriageLevel(request.getTriageLevel());
        emergencyVisit.setChiefComplaint(request.getChiefComplaint());

        emergencyVisit.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : EmergencyVisitStatus.WAITING
        );

        emergencyVisit.setNotes(request.getNotes());

        EmergencyVisit savedVisit =
                emergencyVisitRepository.save(emergencyVisit);

        return mapToResponse(savedVisit);
    }

    @Transactional(readOnly = true)
    public List<EmergencyVisitResponseDTO> getAll() {

        return emergencyVisitRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmergencyVisitResponseDTO getById(Integer id) {

        EmergencyVisit emergencyVisit =
                emergencyVisitRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Emergency visit not found!"
                        ));

        return mapToResponse(emergencyVisit);
    }

    public EmergencyVisitResponseDTO update(
            Integer id,
            EmergencyVisitRequestDTO request) {

        EmergencyVisit emergencyVisit =
                emergencyVisitRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Emergency visit not found!"
                        ));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found!"
                ));

        Doctor doctor = null;

        if (request.getDoctorId() != null) {
            doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Doctor not found!"
                    ));
        }

        emergencyVisit.setPatient(patient);
        emergencyVisit.setDoctor(doctor);

        if (request.getArrivalTime() != null) {
            emergencyVisit.setArrivalTime(request.getArrivalTime());
        }

        emergencyVisit.setTriageLevel(request.getTriageLevel());
        emergencyVisit.setChiefComplaint(request.getChiefComplaint());

        if (request.getStatus() != null) {
            emergencyVisit.setStatus(request.getStatus());
        }

        emergencyVisit.setNotes(request.getNotes());

        EmergencyVisit updatedVisit =
                emergencyVisitRepository.save(emergencyVisit);

        return mapToResponse(updatedVisit);
    }

    public void delete(Integer id) {

        EmergencyVisit emergencyVisit =
                emergencyVisitRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Emergency visit not found!"
                        ));

        emergencyVisitRepository.delete(emergencyVisit);
    }

    private EmergencyVisitResponseDTO mapToResponse(
            EmergencyVisit emergencyVisit) {

        return new EmergencyVisitResponseDTO(
                emergencyVisit.getId(),
                emergencyVisit.getPatient().getId(),
                emergencyVisit.getDoctor() != null
                        ? emergencyVisit.getDoctor().getId()
                        : null,
                emergencyVisit.getArrivalTime(),
                emergencyVisit.getTriageLevel(),
                emergencyVisit.getChiefComplaint(),
                emergencyVisit.getStatus(),
                emergencyVisit.getNotes()
        );
    }
}
