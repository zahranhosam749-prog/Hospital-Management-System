
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.EquipmentMaintenanceRequestDTO;
import com.test1.hospital_management_system.DTO.EquipmentMaintenanceResponseDTO;
import com.test1.hospital_management_system.Model.EquipmentMaintenance;
import com.test1.hospital_management_system.Model.MaintenanceStatus;
import com.test1.hospital_management_system.Model.MedicalEquipment;
import com.test1.hospital_management_system.Repo.EquipmentMaintenanceRepository;
import com.test1.hospital_management_system.Repo.MedicalEquipmentRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class EquipmentMaintenanceService {

    private final EquipmentMaintenanceRepository equipmentMaintenanceRepository;
    private final MedicalEquipmentRepository medicalEquipmentRepository;

    // Create Maintenance
    public EquipmentMaintenanceResponseDTO createMaintenance(EquipmentMaintenanceRequestDTO request) {

        MedicalEquipment equipment = medicalEquipmentRepository.findById(request.getEquipmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical equipment not found!"));

        EquipmentMaintenance maintenance = new EquipmentMaintenance();

        maintenance.setEquipment(equipment);
        maintenance.setMaintenanceType(request.getMaintenanceType());
        maintenance.setMaintenanceDate(request.getMaintenanceDate());
        maintenance.setNextMaintenanceDate(request.getNextMaintenanceDate());
        maintenance.setPerformedBy(request.getPerformedBy());
        maintenance.setMaintenanceCost(
                request.getMaintenanceCost() != null ? request.getMaintenanceCost() : BigDecimal.ZERO);
        maintenance.setDescription(request.getDescription());
        maintenance.setPartsReplaced(request.getPartsReplaced());
        maintenance.setStatus(
                request.getStatus() != null ? request.getStatus() : MaintenanceStatus.SCHEDULED);
        maintenance.setNotes(request.getNotes());

        EquipmentMaintenance savedMaintenance = equipmentMaintenanceRepository.save(maintenance);

        return mapToResponse(savedMaintenance);
    }

    // Get All Maintenance Records
    public List<EquipmentMaintenanceResponseDTO> getAllMaintenance() {

        return equipmentMaintenanceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Maintenance By ID
    public EquipmentMaintenanceResponseDTO getMaintenanceById(Integer id) {

        EquipmentMaintenance maintenance = equipmentMaintenanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Maintenance record not found!"));

        return mapToResponse(maintenance);
    }

    // Update Maintenance
    public EquipmentMaintenanceResponseDTO updateMaintenance(
            Integer id, EquipmentMaintenanceRequestDTO request) {

        EquipmentMaintenance maintenance = equipmentMaintenanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Maintenance record not found!"));

        MedicalEquipment equipment = medicalEquipmentRepository.findById(request.getEquipmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medical equipment not found!"));

        maintenance.setEquipment(equipment);
        maintenance.setMaintenanceType(request.getMaintenanceType());
        maintenance.setMaintenanceDate(request.getMaintenanceDate());
        maintenance.setNextMaintenanceDate(request.getNextMaintenanceDate());
        maintenance.setPerformedBy(request.getPerformedBy());
        maintenance.setMaintenanceCost(
                request.getMaintenanceCost() != null ? request.getMaintenanceCost() : BigDecimal.ZERO);
        maintenance.setDescription(request.getDescription());
        maintenance.setPartsReplaced(request.getPartsReplaced());

        if (request.getStatus() != null) {
            maintenance.setStatus(request.getStatus());
        }

        maintenance.setNotes(request.getNotes());

        EquipmentMaintenance updatedMaintenance = equipmentMaintenanceRepository.save(maintenance);

        return mapToResponse(updatedMaintenance);
    }

    // Delete Maintenance
    public void deleteMaintenance(Integer id) {

        EquipmentMaintenance maintenance = equipmentMaintenanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Maintenance record not found!"));

        equipmentMaintenanceRepository.delete(maintenance);
    }

    // Convert Model To Response DTO
    private EquipmentMaintenanceResponseDTO mapToResponse(EquipmentMaintenance maintenance) {

        return new EquipmentMaintenanceResponseDTO(
                maintenance.getId(),
                maintenance.getEquipment().getId(),
                maintenance.getMaintenanceType(),
                maintenance.getMaintenanceDate(),
                maintenance.getNextMaintenanceDate(),
                maintenance.getPerformedBy(),
                maintenance.getMaintenanceCost(),
                maintenance.getDescription(),
                maintenance.getPartsReplaced(),
                maintenance.getStatus(),
                maintenance.getNotes(),
                maintenance.getCreatedAt(),
                maintenance.getUpdatedAt()
        );
    }
}
