
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.MedicineBatchRequestDTO;
import com.test1.hospital_management_system.DTO.MedicineBatchResponseDTO;
import com.test1.hospital_management_system.Model.MedicineBatchStatus;
import com.test1.hospital_management_system.Service.MedicineBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicine-batches")
@RequiredArgsConstructor
public class MedicineBatchController {

    private final MedicineBatchService medicineBatchService;

    // ADMIN or PHARMACIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    @ResponseStatus(HttpStatus.CREATED)
    public MedicineBatchResponseDTO create(
            @Valid @RequestBody MedicineBatchRequestDTO request) {

        return medicineBatchService.create(request);
    }

    // ADMIN or PHARMACIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public List<MedicineBatchResponseDTO> getAll() {

        return medicineBatchService.getAll();
    }

    // ADMIN or PHARMACIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public MedicineBatchResponseDTO getById(@PathVariable Integer id) {

        return medicineBatchService.getById(id);
    }

    // ADMIN or PHARMACIST
    @GetMapping("/warehouse/{warehouseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public List<MedicineBatchResponseDTO> getByWarehouseId(
            @PathVariable Integer warehouseId) {

        return medicineBatchService.getByWarehouseId(warehouseId);
    }

    // ADMIN or PHARMACIST
    @GetMapping("/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public List<MedicineBatchResponseDTO> getByMedicineId(
            @PathVariable Integer medicineId) {

        return medicineBatchService.getByMedicineId(medicineId);
    }

    // ADMIN or PHARMACIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public List<MedicineBatchResponseDTO> getByStatus(
            @PathVariable MedicineBatchStatus status) {

        return medicineBatchService.getByStatus(status);
    }

    // ADMIN or PHARMACIST
    @GetMapping("/medicine/{medicineId}/warehouse/{warehouseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public List<MedicineBatchResponseDTO> getByMedicineAndWarehouse(
            @PathVariable Integer medicineId,
            @PathVariable Integer warehouseId) {

        return medicineBatchService.getByMedicineAndWarehouse(
                medicineId, warehouseId
        );
    }

    // ADMIN or PHARMACIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public MedicineBatchResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody MedicineBatchRequestDTO request) {

        return medicineBatchService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {

        medicineBatchService.delete(id);
    }
}
