
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.MedicineBatchRequestDTO;
import com.test1.hospital_management_system.DTO.MedicineBatchResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.MedicineBatchRepository;
import com.test1.hospital_management_system.Repo.MedicineRepository;
import com.test1.hospital_management_system.Repo.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MedicineBatchService {

    private final MedicineBatchRepository medicineBatchRepository;
    private final MedicineRepository medicineRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryService inventoryService;

    public MedicineBatchService(
            MedicineBatchRepository medicineBatchRepository,
            MedicineRepository medicineRepository,
            WarehouseRepository warehouseRepository,
            InventoryService inventoryService
    ) {
        this.medicineBatchRepository = medicineBatchRepository;
        this.medicineRepository = medicineRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryService = inventoryService;
    }

    // CREATE
    public MedicineBatchResponseDTO create(MedicineBatchRequestDTO request) {

        Warehouse warehouse = getWarehouse(request.getWarehouseId());
        Medicine medicine = getMedicine(request.getMedicineId());

        validateQuantities(
                request.getQuantity(),
                request.getReservedQuantity()
        );

        validateDates(request.getExpiryDate(), request.getReceivedDate());

        MedicineBatch batch = new MedicineBatch();

        batch.setWarehouse(warehouse);
        batch.setMedicine(medicine);
        batch.setBatchNumber(request.getBatchNumber());
        batch.setExpiryDate(request.getExpiryDate());
        batch.setQuantity(request.getQuantity());
        batch.setReservedQuantity(request.getReservedQuantity());
        batch.setUnitCost(request.getUnitCost());
        batch.setReceivedDate(request.getReceivedDate());
        batch.setNotes(request.getNotes());

        batch.setStatus(determineStatus(
                request.getStatus(),
                request.getExpiryDate(),
                request.getQuantity()
        ));

        updateBatchAvailableQuantity(batch);

        MedicineBatch savedBatch = medicineBatchRepository.save(batch);

        inventoryService.syncInventory(
                warehouse.getId(),
                medicine.getId(),
                warehouse,
                medicine
        );

        return mapToResponse(savedBatch);
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public MedicineBatchResponseDTO getById(Integer id) {

        MedicineBatch batch = medicineBatchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Batch Not Found"
                ));

        return mapToResponse(batch);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<MedicineBatchResponseDTO> getAll() {

        return medicineBatchRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY WAREHOUSE
    @Transactional(readOnly = true)
    public List<MedicineBatchResponseDTO> getByWarehouseId(Integer warehouseId) {

        getWarehouse(warehouseId);

        return medicineBatchRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY MEDICINE
    @Transactional(readOnly = true)
    public List<MedicineBatchResponseDTO> getByMedicineId(Integer medicineId) {

        getMedicine(medicineId);

        return medicineBatchRepository.findByMedicineId(medicineId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY STATUS
    @Transactional(readOnly = true)
    public List<MedicineBatchResponseDTO> getByStatus(
            MedicineBatchStatus status
    ) {

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch status is required"
            );
        }

        return medicineBatchRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY MEDICINE AND WAREHOUSE
    @Transactional(readOnly = true)
    public List<MedicineBatchResponseDTO> getByMedicineAndWarehouse(
            Integer medicineId,
            Integer warehouseId
    ) {

        getMedicine(medicineId);
        getWarehouse(warehouseId);

        return medicineBatchRepository
                .findByMedicineIdAndWarehouseId(medicineId, warehouseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE
    public MedicineBatchResponseDTO update(
            Integer id,
            MedicineBatchRequestDTO request
    ) {

        MedicineBatch batch = medicineBatchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Batch Not Found"
                ));

        // Keep old warehouse and medicine IDs
        Integer oldWarehouseId = batch.getWarehouse().getId();
        Integer oldMedicineId = batch.getMedicine().getId();

        Warehouse warehouse = getWarehouse(request.getWarehouseId());
        Medicine medicine = getMedicine(request.getMedicineId());

        validateQuantities(
                request.getQuantity(),
                request.getReservedQuantity()
        );

        validateDates(request.getExpiryDate(), request.getReceivedDate());

        batch.setWarehouse(warehouse);
        batch.setMedicine(medicine);
        batch.setBatchNumber(request.getBatchNumber());
        batch.setExpiryDate(request.getExpiryDate());
        batch.setQuantity(request.getQuantity());
        batch.setReservedQuantity(request.getReservedQuantity());
        batch.setUnitCost(request.getUnitCost());
        batch.setReceivedDate(request.getReceivedDate());
        batch.setNotes(request.getNotes());

        batch.setStatus(determineStatus(
                request.getStatus(),
                request.getExpiryDate(),
                request.getQuantity()
        ));

        updateBatchAvailableQuantity(batch);

        MedicineBatch updatedBatch = medicineBatchRepository.save(batch);

        // Update old inventory if warehouse or medicine changed
        if (!oldWarehouseId.equals(warehouse.getId())
                || !oldMedicineId.equals(medicine.getId())) {

            inventoryService.syncInventory(
                    oldWarehouseId,
                    oldMedicineId,
                    null,
                    null
            );
        }

        // Update new inventory
        inventoryService.syncInventory(
                warehouse.getId(),
                medicine.getId(),
                warehouse,
                medicine
        );

        return mapToResponse(updatedBatch);
    }

    // DELETE
    public void delete(Integer id) {

        MedicineBatch batch = medicineBatchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Batch Not Found"
                ));

        Integer warehouseId = batch.getWarehouse().getId();
        Integer medicineId = batch.getMedicine().getId();

        medicineBatchRepository.delete(batch);

        // Recalculate inventory after deletion
        inventoryService.syncInventory(
                warehouseId,
                medicineId,
                null,
                null
        );
    }

    // UPDATE BATCH AVAILABLE QUANTITY
    private void updateBatchAvailableQuantity(MedicineBatch batch) {

        if (batch.getStatus() == MedicineBatchStatus.AVAILABLE
                && !batch.getExpiryDate().isBefore(LocalDate.now())) {

            batch.setAvailableQuantity(
                    batch.getQuantity() - batch.getReservedQuantity()
            );

        } else {
            batch.setAvailableQuantity(0);
        }
    }

    // GET WAREHOUSE
    private Warehouse getWarehouse(Integer warehouseId) {

        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Warehouse Not Found"
                ));
    }

    // GET MEDICINE
    private Medicine getMedicine(Integer medicineId) {

        return medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));
    }

    // VALIDATE QUANTITIES
    private void validateQuantities(
            Integer quantity,
            Integer reservedQuantity
    ) {

        if (quantity == null || reservedQuantity == null
                || quantity < 0 || reservedQuantity < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantities cannot be negative or null"
            );
        }

        if (reservedQuantity > quantity) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reserved quantity cannot exceed total quantity"
            );
        }
    }

    // VALIDATE DATES
    private void validateDates(
            LocalDate expiryDate,
            LocalDate receivedDate
    ) {

        if (expiryDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiry date is required"
            );
        }

        if (receivedDate != null && receivedDate.isAfter(expiryDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Received date cannot be after expiry date"
            );
        }
    }

    // DETERMINE STATUS
    private MedicineBatchStatus determineStatus(
            MedicineBatchStatus requestedStatus,
            LocalDate expiryDate,
            Integer quantity
    ) {

        if (expiryDate.isBefore(LocalDate.now())) {
            return MedicineBatchStatus.EXPIRED;
        }

        if (quantity == 0) {
            return MedicineBatchStatus.DEPLETED;
        }

        if (requestedStatus == null) {
            return MedicineBatchStatus.AVAILABLE;
        }

        return requestedStatus;
    }

    // MAP TO RESPONSE DTO
    private MedicineBatchResponseDTO mapToResponse(MedicineBatch batch) {

        return new MedicineBatchResponseDTO(
                batch.getId(),
                batch.getWarehouse().getId(),
                batch.getWarehouse().getName(),
                batch.getMedicine().getId(),
                batch.getMedicine().getName(),
                batch.getBatchNumber(),
                batch.getExpiryDate(),
                batch.getQuantity(),
                batch.getReservedQuantity(),
                batch.getAvailableQuantity(),
                batch.getUnitCost(),
                batch.getReceivedDate(),
                batch.getStatus(),
                batch.getNotes(),
                batch.getCreatedAt(),
                batch.getUpdatedAt()
        );
    }
}
