
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.NurseRequestDTO;
import com.test1.hospital_management_system.DTO.NurseResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.Nurse;
import com.test1.hospital_management_system.Model.User;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.NurseRepository;
import com.test1.hospital_management_system.Repo.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class NurseService {

    private final NurseRepository nurseRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    // Create Nurse
    public NurseResponseDTO create(NurseRequestDTO request) {

        validateEmail(request.getEmail(), null);
        validateLicenseNumber(request.getLicenseNumber(), null);

        Department department = findDepartment(request.getDepartmentId());

        User user = null;

        if (request.getUserId() != null) {
            user = findUser(request.getUserId());
            validateUserAssignment(request.getUserId(), null);
        }

        Nurse nurse = new Nurse();

        nurse.setName(request.getName());
        nurse.setEmail(request.getEmail());
        nurse.setPhone(request.getPhone());
        nurse.setLicenseNumber(request.getLicenseNumber());
        nurse.setDepartment(department);
        nurse.setUser(user);

        Nurse savedNurse = nurseRepository.save(nurse);

        return mapToResponse(savedNurse);
    }

    // Get Nurse By ID
    @Transactional(readOnly = true)
    public NurseResponseDTO getById(Integer id) {

        Nurse nurse = findNurse(id);

        return mapToResponse(nurse);
    }

    // Get All Nurses
    @Transactional(readOnly = true)
    public List<NurseResponseDTO> getAll() {

        return nurseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Nurse
    public NurseResponseDTO update(Integer id, NurseRequestDTO request) {

        Nurse nurse = findNurse(id);

        validateEmail(request.getEmail(), id);
        validateLicenseNumber(request.getLicenseNumber(), id);

        Department department = findDepartment(request.getDepartmentId());

        User user = null;

        if (request.getUserId() != null) {
            user = findUser(request.getUserId());
            validateUserAssignment(request.getUserId(), id);
        }

        nurse.setName(request.getName());
        nurse.setEmail(request.getEmail());
        nurse.setPhone(request.getPhone());
        nurse.setLicenseNumber(request.getLicenseNumber());
        nurse.setDepartment(department);
        nurse.setUser(user);

        Nurse updatedNurse = nurseRepository.save(nurse);

        return mapToResponse(updatedNurse);
    }

    // Delete Nurse
    public void delete(Integer id) {

        Nurse nurse = findNurse(id);

        nurseRepository.delete(nurse);
    }

    // Find Nurse
    private Nurse findNurse(Integer id) {

        return nurseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nurse not found"));
    }

    // Find Department
    private Department findDepartment(Integer departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    // Find User
    private User findUser(Integer userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Validate Email
    private void validateEmail(String email, Integer nurseId) {

        boolean exists = nurseId == null
                ? nurseRepository.existsByEmail(email)
                : nurseRepository.existsByEmailAndIdNot(email, nurseId);

        if (exists) {
            throw new RuntimeException("Email already exists");
        }
    }

    // Validate License Number
    private void validateLicenseNumber(String licenseNumber, Integer nurseId) {

        boolean exists = nurseId == null
                ? nurseRepository.existsByLicenseNumber(licenseNumber)
                : nurseRepository.existsByLicenseNumberAndIdNot(licenseNumber, nurseId);

        if (exists) {
            throw new RuntimeException("License number already exists");
        }
    }

    // Validate User Assignment
    private void validateUserAssignment(Integer userId, Integer nurseId) {

        boolean exists = nurseId == null
                ? nurseRepository.existsByUserId(userId)
                : nurseRepository.existsByUserIdAndIdNot(userId, nurseId);

        if (exists) {
            throw new RuntimeException("User is already assigned to another nurse");
        }
    }

    // Convert Nurse To Response DTO
    private NurseResponseDTO mapToResponse(Nurse nurse) {

        return new NurseResponseDTO(
                nurse.getId(),
                nurse.getName(),
                nurse.getEmail(),
                nurse.getPhone(),
                nurse.getLicenseNumber(),
                nurse.getDepartment().getName(),
                nurse.getUser() != null
                        ? nurse.getUser().getId()
                        : null
        );
    }
}
