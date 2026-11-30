package com.test1.hospital_management_system.Service;
import com.test1.hospital_management_system.DTO.DepartmentRequestDTO;
import com.test1.hospital_management_system.DTO.DepartmentResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public DepartmentResponseDTO create(DepartmentRequestDTO request) {
        Department department = new Department();
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        Department savedDepartment = departmentRepository.save(department);

        return new DepartmentResponseDTO(
                savedDepartment.getId(),
                savedDepartment.getName(),
                savedDepartment.getDescription()
        );
    }

    public DepartmentResponseDTO getById(Integer id) {
        Department department = departmentRepository.findById(id).orElseThrow(()->new RuntimeException("Department  not found"));
        return new DepartmentResponseDTO(
                department.getId(),
                department.getName(),
                department.getDescription()
        );

    }
    public List<DepartmentResponseDTO> getAll() {
        return departmentRepository.findAll()
                .stream()
                .map(department -> new DepartmentResponseDTO(
                        department.getId(),
                        department.getName(),
                        department.getDescription()
                ))
                .toList();
    }
    public  DepartmentResponseDTO update(Integer id, DepartmentRequestDTO request) {
        Department department = departmentRepository.findById(id).orElseThrow(()->new RuntimeException("Department  not found"));
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        Department savedDepartment = departmentRepository.save(department);
        return new DepartmentResponseDTO(
                savedDepartment.getId(),
                savedDepartment.getName(),
                savedDepartment.getDescription()
        );
    }
    public void delete(Integer id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        departmentRepository.delete(department);
    }


}