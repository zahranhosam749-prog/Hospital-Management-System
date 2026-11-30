
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.InventoryRequestDTO;
import com.test1.hospital_management_system.DTO.InventoryResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.InventoryRepository;
import com.test1.hospital_management_system.Repo.MedicineRepository;
import com.test1.hospital_management_system.Repo.WarehouseRepository;
import com.test1.hospital_management_system.Repo.MedicineBatchRepository;

import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;

    // CREATE INVENTORY

    // SYNC INVENTORY WITH MEDICINE BATCHES

    public void syncInventory(
            Integer warehouseId,
            Integer medicineId,
            Warehouse warehouse,
            Medicine medicine
    ) {

        Inventory inventory = inventoryRepository
                .findByWarehouseIdAndMedicineId(
                        warehouseId,
                        medicineId
                )
                .orElseGet(() -> {

                    Inventory newInventory = new Inventory();

                    Warehouse targetWarehouse = warehouse != null
                            ? warehouse
                            : warehouseRepository.findById(warehouseId)
                              .orElseThrow(() -> new ResponseStatusException(
                                      HttpStatus.NOT_FOUND,
                                      "Warehouse not found!"
                              ));

                    Medicine targetMedicine = medicine != null
                            ? medicine
                            : medicineRepository.findById(medicineId)
                              .orElseThrow(() -> new ResponseStatusException(
                                      HttpStatus.NOT_FOUND,
                                      "Medicine not found!"
                              ));

                    newInventory.setWarehouse(targetWarehouse);
                    newInventory.setMedicine(targetMedicine);

                    newInventory.setQuantity(0);
                    newInventory.setReservedQuantity(0);
                    newInventory.setAvailableQuantity(0);

                    newInventory.setMinimumStockLevel(0);
                    newInventory.setReorderLevel(0);

                    return newInventory;
                });

        List<MedicineBatch> batches =
                medicineBatchRepository.findByMedicineIdAndWarehouseId(
                        medicineId,
                        warehouseId
                );

        int totalQuantity = batches.stream()
                .mapToInt(MedicineBatch::getQuantity)
                .sum();

        int totalReservedQuantity = batches.stream()
                .mapToInt(MedicineBatch::getReservedQuantity)
                .sum();

        int totalAvailableQuantity = batches.stream()
                .filter(batch ->
                        batch.getStatus() == MedicineBatchStatus.AVAILABLE
                                && !batch.getExpiryDate().isBefore(
                                java.time.LocalDate.now()
                        )
                )
                .mapToInt(batch ->
                        batch.getQuantity() - batch.getReservedQuantity()
                )
                .sum();

        inventory.setQuantity(totalQuantity);
        inventory.setReservedQuantity(totalReservedQuantity);
        inventory.setAvailableQuantity(totalAvailableQuantity);

        inventory.setLastStockUpdate(
                java.time.LocalDateTime.now()
        );

        inventoryRepository.save(inventory);
    }


    public InventoryResponseDTO createInventory(InventoryRequestDTO request) {

        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Warehouse not found!"
                ));

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine not found!"
                ));

        if (inventoryRepository.existsByWarehouseIdAndMedicineId(
                request.getWarehouseId(),
                request.getMedicineId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This medicine already exists in this warehouse!"
            );
        }

        validateStockLevels(
                request.getMinimumStockLevel(),
                request.getMaximumStockLevel(),
                request.getReorderLevel()
        );

        Inventory inventory = new Inventory();

        inventory.setWarehouse(warehouse);
        inventory.setMedicine(medicine);

        inventory.setQuantity(0);
        inventory.setReservedQuantity(0);
        inventory.setAvailableQuantity(0);

        inventory.setMinimumStockLevel(
                request.getMinimumStockLevel() == null
                        ? 0 : request.getMinimumStockLevel()
        );

        inventory.setMaximumStockLevel(request.getMaximumStockLevel());

        inventory.setReorderLevel(
                request.getReorderLevel() == null
                        ? 0 : request.getReorderLevel()
        );

        inventory.setNotes(request.getNotes());

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }

    // GET ALL INVENTORY

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET INVENTORY BY ID

    @Transactional(readOnly = true)
    public InventoryResponseDTO getInventoryById(Integer id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found!"
                ));

        return mapToResponse(inventory);
    }

    // UPDATE INVENTORY


    public InventoryResponseDTO updateInventory(
            Integer id,
            InventoryRequestDTO request) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found!"
                ));

        // Prevent changing warehouse
        if (request.getWarehouseId() != null
                && !request.getWarehouseId().equals(
                inventory.getWarehouse().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change warehouse of an existing inventory!"
            );
        }

        // Prevent changing medicine
        if (request.getMedicineId() != null
                && !request.getMedicineId().equals(
                inventory.getMedicine().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot change medicine of an existing inventory!"
            );
        }

        validateStockLevels(
                request.getMinimumStockLevel() != null
                        ? request.getMinimumStockLevel()
                        : inventory.getMinimumStockLevel(),

                request.getMaximumStockLevel() != null
                        ? request.getMaximumStockLevel()
                        : inventory.getMaximumStockLevel(),

                request.getReorderLevel() != null
                        ? request.getReorderLevel()
                        : inventory.getReorderLevel()
        );

        if (request.getMinimumStockLevel() != null) {
            inventory.setMinimumStockLevel(
                    request.getMinimumStockLevel()
            );
        }

        if (request.getMaximumStockLevel() != null) {
            inventory.setMaximumStockLevel(
                    request.getMaximumStockLevel()
            );
        }

        if (request.getReorderLevel() != null) {
            inventory.setReorderLevel(
                    request.getReorderLevel()
            );
        }

        if (request.getNotes() != null) {
            inventory.setNotes(request.getNotes());
        }

        Inventory updatedInventory = inventoryRepository.save(inventory);

        return mapToResponse(updatedInventory);
    }

    // DELETE INVENTORY

    public void deleteInventory(Integer id) {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory not found!"
                ));

        boolean hasBatches = !medicineBatchRepository
                .findByMedicineIdAndWarehouseId(
                        inventory.getMedicine().getId(),
                        inventory.getWarehouse().getId()
                )
                .isEmpty();

        if (hasBatches) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete inventory while medicine batches exist!"
            );
        }

        inventoryRepository.delete(inventory);
    }

    // GET INVENTORY BY WAREHOUSE

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getInventoryByWarehouse(Integer warehouseId) {

        if (!warehouseRepository.existsById(warehouseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Warehouse not found!"
            );
        }

        return inventoryRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET INVENTORY BY MEDICINE

    @Transactional(readOnly = true)
    public List<InventoryResponseDTO> getInventoryByMedicine(Integer medicineId) {

        if (!medicineRepository.existsById(medicineId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Medicine not found!"
            );
        }

        return inventoryRepository.findByMedicineId(medicineId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // VALIDATE STOCK LEVELS

    private void validateStockLevels(
            Integer minimumStockLevel,
            Integer maximumStockLevel,
            Integer reorderLevel) {

        if (minimumStockLevel != null && minimumStockLevel < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum stock level cannot be negative!"
            );
        }

        if (maximumStockLevel != null && maximumStockLevel < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum stock level cannot be negative!"
            );
        }

        if (reorderLevel != null && reorderLevel < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reorder level cannot be negative!"
            );
        }

        if (minimumStockLevel != null
                && maximumStockLevel != null
                && maximumStockLevel < minimumStockLevel) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum stock level cannot be less than minimum stock level!"
            );
        }
    }

    // MAP TO RESPONSE DTO

    private InventoryResponseDTO mapToResponse(Inventory inventory) {

        return new InventoryResponseDTO(
                inventory.getId(),
                inventory.getWarehouse().getId(),
                inventory.getWarehouse().getName(),
                inventory.getMedicine().getId(),
                inventory.getMedicine().getName(),
                inventory.getQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getMinimumStockLevel(),
                inventory.getMaximumStockLevel(),
                inventory.getReorderLevel(),
                inventory.getLastStockUpdate(),
                inventory.getNotes(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}
