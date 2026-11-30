
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.EquipmentMaintenanceRequestDTO;
import com.test1.hospital_management_system.DTO.EquipmentMaintenanceResponseDTO;
import com.test1.hospital_management_system.Service.EquipmentMaintenanceService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-maintenance")
@AllArgsConstructor
public class EquipmentMaintenanceController {

    private final EquipmentMaintenanceService equipmentMaintenanceService;

    // Create Maintenance
    @PostMapping
    public ResponseEntity<EquipmentMaintenanceResponseDTO> createMaintenance(
            @Valid @RequestBody EquipmentMaintenanceRequestDTO request) {

        return new ResponseEntity<>(
                equipmentMaintenanceService.createMaintenance(request),
                HttpStatus.CREATED
        );
    }

    // Get All Maintenance Records
    @GetMapping
    public ResponseEntity<List<EquipmentMaintenanceResponseDTO>> getAllMaintenance() {

        return ResponseEntity.ok(equipmentMaintenanceService.getAllMaintenance());
    }

    // Get Maintenance By ID
    @GetMapping("/{id}")
    public ResponseEntity<EquipmentMaintenanceResponseDTO> getMaintenanceById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(equipmentMaintenanceService.getMaintenanceById(id));
    }

    // Update Maintenance
    @PutMapping("/{id}")
    public ResponseEntity<EquipmentMaintenanceResponseDTO> updateMaintenance(
            @PathVariable Integer id,
            @Valid @RequestBody EquipmentMaintenanceRequestDTO request) {

        return ResponseEntity.ok(
                equipmentMaintenanceService.updateMaintenance(id, request)
        );
    }

    // Delete Maintenance
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaintenance(@PathVariable Integer id) {

        equipmentMaintenanceService.deleteMaintenance(id);

        return ResponseEntity.noContent().build();
    }
}
