
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PatientRequestDTO;
import com.test1.hospital_management_system.DTO.PatientResponseDTO;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Model.User;
import com.test1.hospital_management_system.Repo.PatientRepository;
import com.test1.hospital_management_system.Repo.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    // Create Patient
    public PatientResponseDTO create(PatientRequestDTO request) {

        User user = null;

        if (request.getUserId() != null) {
            user = findUser(request.getUserId());
            validateUserAssignment(request.getUserId(), null);
        }

        Patient patient = new Patient();

        patient.setName(request.getName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        patient.setAddress(request.getAddress());
        patient.setBloodType(request.getBloodType());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setUser(user);

        Patient savedPatient = patientRepository.save(patient);

        return mapToResponse(savedPatient);
    }

    // Get Patient By ID
    @Transactional(readOnly = true)
    public PatientResponseDTO getById(Integer id) {

        Patient patient = findPatient(id);

        return mapToResponse(patient);
    }

    // Get All Patients
    @Transactional(readOnly = true)
    public List<PatientResponseDTO> getAll() {

        return patientRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Patient
    public PatientResponseDTO update(Integer id, PatientRequestDTO request) {

        Patient patient = findPatient(id);

        User user = null;

        if (request.getUserId() != null) {
            user = findUser(request.getUserId());
            validateUserAssignment(request.getUserId(), id);
        }

        patient.setName(request.getName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        patient.setPhone(request.getPhone());
        patient.setAddress(request.getAddress());
        patient.setBloodType(request.getBloodType());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setUser(user);

        Patient updatedPatient = patientRepository.save(patient);

        return mapToResponse(updatedPatient);
    }

    // Delete Patient
    public void delete(Integer id) {

        Patient patient = findPatient(id);

        patientRepository.delete(patient);
    }

    // Find Patient
    private Patient findPatient(Integer id) {

        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    // Find User
    private User findUser(Integer userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Validate User Assignment
    private void validateUserAssignment(Integer userId, Integer patientId) {

        boolean exists = patientId == null
                ? patientRepository.existsByUserId(userId)
                : patientRepository.existsByUserIdAndIdNot(userId, patientId);

        if (exists) {
            throw new RuntimeException(
                    "User is already assigned to another patient"
            );
        }
    }

    // Convert Patient To Response DTO
    private PatientResponseDTO mapToResponse(Patient patient) {

        return new PatientResponseDTO(
                patient.getId(),
                patient.getName(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getPhone(),
                patient.getAddress(),
                patient.getBloodType(),
                patient.getEmergencyContactName(),
                patient.getEmergencyContactPhone(),
                patient.getUser() != null
                        ? patient.getUser().getId()
                        : null
        );
    }
}
