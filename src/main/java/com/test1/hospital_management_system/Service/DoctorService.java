
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.DoctorRequestDTO;
import com.test1.hospital_management_system.DTO.DoctorResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.Doctor;
import com.test1.hospital_management_system.Model.User;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.DoctorRepository;
import com.test1.hospital_management_system.Repo.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    // Create Doctor
    public DoctorResponseDTO create(DoctorRequestDTO request) {

        validateEmail(request.getEmail(), null);
        validateLicenseNumber(request.getLicenseNumber(), null);

        Department department = findDepartment(request.getDepartmentId());

        User user = findUser(request.getUserId());

        validateUserAssignment(request.getUserId(), null);

        Doctor doctor = new Doctor();

        doctor.setName(request.getName());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setDepartment(department);
        doctor.setUser(user);

        Doctor savedDoctor = doctorRepository.save(doctor);

        return mapToResponse(savedDoctor);
    }

    // Get Doctor By ID
    @Transactional(readOnly = true)
    public DoctorResponseDTO getById(Integer id) {

        Doctor doctor = findDoctor(id);

        return mapToResponse(doctor);
    }

    // Get All Doctors
    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAll() {

        return doctorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Doctor
    public DoctorResponseDTO update(Integer id, DoctorRequestDTO request) {

        Doctor doctor = findDoctor(id);

        validateEmail(request.getEmail(), id);
        validateLicenseNumber(request.getLicenseNumber(), id);

        Department department = findDepartment(request.getDepartmentId());

        User user = findUser(request.getUserId());

        validateUserAssignment(request.getUserId(), id);

        doctor.setName(request.getName());
        doctor.setEmail(request.getEmail());
        doctor.setPhone(request.getPhone());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setYearsOfExperience(request.getYearsOfExperience());
        doctor.setDepartment(department);
        doctor.setUser(user);

        Doctor updatedDoctor = doctorRepository.save(doctor);

        return mapToResponse(updatedDoctor);
    }

    // Delete Doctor
    public void delete(Integer id) {

        Doctor doctor = findDoctor(id);

        doctorRepository.delete(doctor);
    }

    // Find Doctor
    private Doctor findDoctor(Integer id) {

        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));
    }

    // Find Department
    private Department findDepartment(Integer departmentId) {

        return departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));
    }

    // Find User (Optional)
    private User findUser(Integer userId) {

        if (userId == null) {
            return null;
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Validate Email
    private void validateEmail(String email, Integer doctorId) {

        boolean exists = doctorId == null
                ? doctorRepository.existsByEmail(email)
                : doctorRepository.existsByEmailAndIdNot(email, doctorId);

        if (exists) {
            throw new RuntimeException("Doctor email already exists");
        }
    }

    // Validate License Number
    private void validateLicenseNumber(String licenseNumber, Integer doctorId) {

        boolean exists = doctorId == null
                ? doctorRepository.existsByLicenseNumber(licenseNumber)
                : doctorRepository.existsByLicenseNumberAndIdNot(
                licenseNumber, doctorId);

        if (exists) {
            throw new RuntimeException("Doctor license number already exists");
        }
    }

    // Validate User Assignment
    private void validateUserAssignment(Integer userId, Integer doctorId) {

        if (userId == null) {
            return;
        }

        boolean exists = doctorId == null
                ? doctorRepository.existsByUserId(userId)
                : doctorRepository.existsByUserIdAndIdNot(userId, doctorId);

        if (exists) {
            throw new RuntimeException(
                    "This user is already assigned to another doctor");
        }
    }

    // Convert Entity To Response DTO
    private DoctorResponseDTO mapToResponse(Doctor doctor) {

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getPhone(),
                doctor.getSpecialization(),
                doctor.getLicenseNumber(),
                doctor.getYearsOfExperience(),
                doctor.getDepartment().getName(),
                doctor.getUser() != null
                        ? doctor.getUser().getId()
                        : null
        );
    }
}
