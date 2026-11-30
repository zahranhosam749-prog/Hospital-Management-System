
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.MedicalEquipmentRequestDTO;
import com.test1.hospital_management_system.DTO.MedicalEquipmentResponseDTO;
import com.test1.hospital_management_system.Service.MedicalEquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-equipment")
@RequiredArgsConstructor
public class MedicalEquipmentController {

    private final MedicalEquipmentService medicalEquipmentService;

    @PostMapping
    public ResponseEntity<MedicalEquipmentResponseDTO> create(
            @RequestBody MedicalEquipmentRequestDTO request) {

        return new ResponseEntity<>(
                medicalEquipmentService.create(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<List<MedicalEquipmentResponseDTO>> getAll() {

        return ResponseEntity.ok(medicalEquipmentService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalEquipmentResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(medicalEquipmentService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalEquipmentResponseDTO> update(
            @PathVariable Integer id,
            @RequestBody MedicalEquipmentRequestDTO request) {

        return ResponseEntity.ok(
                medicalEquipmentService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {

        medicalEquipmentService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
