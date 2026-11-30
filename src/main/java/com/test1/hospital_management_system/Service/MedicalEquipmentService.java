
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.MedicalEquipmentRequestDTO;
import com.test1.hospital_management_system.DTO.MedicalEquipmentResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.EquipmentStatus;
import com.test1.hospital_management_system.Model.MedicalEquipment;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.MedicalEquipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicalEquipmentService {

    private final MedicalEquipmentRepository medicalEquipmentRepository;
    private final DepartmentRepository departmentRepository;

    public MedicalEquipmentResponseDTO create(MedicalEquipmentRequestDTO request) {

        if (medicalEquipmentRepository.existsByEquipmentCode(request.getEquipmentCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Equipment code already exists!"
            );
        }

        if (request.getSerialNumber() != null
                && medicalEquipmentRepository.existsBySerialNumber(request.getSerialNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Serial number already exists!"
            );
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found!"
                ));

        MedicalEquipment equipment = new MedicalEquipment();

        equipment.setName(request.getName());
        equipment.setEquipmentCode(request.getEquipmentCode());
        equipment.setSerialNumber(request.getSerialNumber());
        equipment.setModel(request.getModel());
        equipment.setManufacturer(request.getManufacturer());
        equipment.setCategory(request.getCategory());
        equipment.setDepartment(department);
        equipment.setPurchaseDate(request.getPurchaseDate());
        equipment.setPurchasePrice(request.getPurchasePrice());
        equipment.setWarrantyStartDate(request.getWarrantyStartDate());
        equipment.setWarrantyEndDate(request.getWarrantyEndDate());
        equipment.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : EquipmentStatus.AVAILABLE
        );
        equipment.setLocation(request.getLocation());
        equipment.setNotes(request.getNotes());

        MedicalEquipment savedEquipment = medicalEquipmentRepository.save(equipment);

        return mapToResponse(savedEquipment);
    }

    @Transactional(readOnly = true)
    public List<MedicalEquipmentResponseDTO> getAll() {

        return medicalEquipmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicalEquipmentResponseDTO getById(Integer id) {

        MedicalEquipment equipment = medicalEquipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical equipment not found!"
                ));

        return mapToResponse(equipment);
    }

    public MedicalEquipmentResponseDTO update(
            Integer id,
            MedicalEquipmentRequestDTO request) {

        MedicalEquipment equipment = medicalEquipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical equipment not found!"
                ));

        if (medicalEquipmentRepository.existsByEquipmentCodeAndIdNot(
                request.getEquipmentCode(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Equipment code already exists!"
            );
        }

        if (request.getSerialNumber() != null
                && medicalEquipmentRepository.existsBySerialNumberAndIdNot(
                request.getSerialNumber(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Serial number already exists!"
            );
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department not found!"
                ));

        equipment.setName(request.getName());
        equipment.setEquipmentCode(request.getEquipmentCode());
        equipment.setSerialNumber(request.getSerialNumber());
        equipment.setModel(request.getModel());
        equipment.setManufacturer(request.getManufacturer());
        equipment.setCategory(request.getCategory());
        equipment.setDepartment(department);
        equipment.setPurchaseDate(request.getPurchaseDate());
        equipment.setPurchasePrice(request.getPurchasePrice());
        equipment.setWarrantyStartDate(request.getWarrantyStartDate());
        equipment.setWarrantyEndDate(request.getWarrantyEndDate());

        if (request.getStatus() != null) {
            equipment.setStatus(request.getStatus());
        }

        equipment.setLocation(request.getLocation());
        equipment.setNotes(request.getNotes());

        MedicalEquipment updatedEquipment =
                medicalEquipmentRepository.save(equipment);

        return mapToResponse(updatedEquipment);
    }

    public void delete(Integer id) {

        MedicalEquipment equipment = medicalEquipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical equipment not found!"
                ));

        medicalEquipmentRepository.delete(equipment);
    }

    private MedicalEquipmentResponseDTO mapToResponse(
            MedicalEquipment equipment) {

        return new MedicalEquipmentResponseDTO(
                equipment.getId(),
                equipment.getName(),
                equipment.getEquipmentCode(),
                equipment.getSerialNumber(),
                equipment.getModel(),
                equipment.getManufacturer(),
                equipment.getCategory(),
                equipment.getDepartment().getId(),
                equipment.getPurchaseDate(),
                equipment.getPurchasePrice(),
                equipment.getWarrantyStartDate(),
                equipment.getWarrantyEndDate(),
                equipment.getStatus(),
                equipment.getLocation(),
                equipment.getNotes(),
                equipment.getCreatedAt(),
                equipment.getUpdatedAt()
        );
    }
}
