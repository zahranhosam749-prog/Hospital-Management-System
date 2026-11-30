
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.LabRequestRequestDTO;
import com.test1.hospital_management_system.DTO.LabRequestResponseDTO;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.LabRequest;
import com.test1.hospital_management_system.Model.LabRequestStatus;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.LabRequestRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class LabRequestService {

    private final LabRequestRepository labRequestRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public LabRequestResponseDTO create(LabRequestRequestDTO request) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found!"
                ));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doctor not found!"
                ));

        LabRequest labRequest = new LabRequest();

        labRequest.setPatient(patient);
        labRequest.setDoctor(doctor);
        labRequest.setRequestDate(request.getRequestDate());

        labRequest.setStatus(
                request.getStatus() == null
                        ? LabRequestStatus.REQUESTED
                        : request.getStatus()
        );

        labRequest.setNotes(request.getNotes());

        return mapToResponse(labRequestRepository.save(labRequest));
    }

    @Transactional(readOnly = true)
    public List<LabRequestResponseDTO> findAll() {

        return labRequestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LabRequestResponseDTO findById(Integer id) {

        LabRequest labRequest = labRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab request not found!"
                ));

        return mapToResponse(labRequest);
    }

    @Transactional(readOnly = true)
    public List<LabRequestResponseDTO> findByPatientId(Integer patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Patient not found!"
            );
        }

        return labRequestRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LabRequestResponseDTO> findByDoctorId(Integer doctorId) {

        if (!doctorRepository.existsById(doctorId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Doctor not found!"
            );
        }

        return labRequestRepository.findByDoctorId(doctorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LabRequestResponseDTO> findByStatus(
            LabRequestStatus status) {

        return labRequestRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public LabRequestResponseDTO update(
            Integer id,
            LabRequestRequestDTO request) {

        LabRequest labRequest = labRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab request not found!"
                ));

        if (request.getPatientId() != null) {

            Patient patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Patient not found!"
                    ));

            labRequest.setPatient(patient);
        }

        if (request.getDoctorId() != null) {

            Doctor doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Doctor not found!"
                    ));

            labRequest.setDoctor(doctor);
        }

        if (request.getRequestDate() != null) {
            labRequest.setRequestDate(request.getRequestDate());
        }

        if (request.getStatus() != null) {
            labRequest.setStatus(request.getStatus());
        }

        if (request.getNotes() != null) {
            labRequest.setNotes(request.getNotes());
        }

        return mapToResponse(labRequestRepository.save(labRequest));
    }

    public void delete(Integer id) {

        LabRequest labRequest = labRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab request not found!"
                ));

        labRequestRepository.delete(labRequest);
    }

    private LabRequestResponseDTO mapToResponse(LabRequest labRequest) {

        return new LabRequestResponseDTO(
                labRequest.getId(),
                labRequest.getPatient().getId(),
                labRequest.getDoctor().getId(),
                labRequest.getRequestDate(),
                labRequest.getStatus(),
                labRequest.getNotes()
        );
    }
}
