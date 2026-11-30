
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.StockMovementRequestDTO;
import com.test1.hospital_management_system.DTO.StockMovementResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final WarehouseRepository warehouseRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;

    public StockMovementService(
            StockMovementRepository stockMovementRepository,
            MedicineBatchRepository medicineBatchRepository,
            WarehouseRepository warehouseRepository,
            MedicineRepository medicineRepository,
            UserRepository userRepository,
            InventoryService inventoryService
    ) {
        this.stockMovementRepository = stockMovementRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.warehouseRepository = warehouseRepository;
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
    }

    // CREATE STOCK MOVEMENT
    public StockMovementResponseDTO create(StockMovementRequestDTO request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movement request is required"
            );
        }

        validateRequest(request);

        Warehouse warehouse = getWarehouse(request.getWarehouseId());
        Medicine medicine = getMedicine(request.getMedicineId());

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user is required"
            );
        }

        String currentEmail = authentication.getName();

        User performedBy = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"
                ));

        StockMovementType movementType = request.getMovementType();

        if (isIncomingMovement(movementType)) {

            processIncomingMovement(
                    request,
                    warehouse,
                    medicine
            );

        } else if (isOutgoingMovement(movementType)) {

            processOutgoingMovement(
                    request,
                    warehouse,
                    medicine
            );

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported movement type"
            );
        }

        MedicineBatch batch = getBatch(
                request.getWarehouseId(),
                request.getMedicineId(),
                request.getBatchNumber()
        );

        StockMovement movement = new StockMovement();

        movement.setWarehouse(warehouse);
        movement.setMedicine(medicine);
        movement.setMovementType(movementType);
        movement.setQuantity(request.getQuantity());

        movement.setReferenceType(request.getReferenceType());
        movement.setReferenceId(request.getReferenceId());

        movement.setBatchNumber(batch.getBatchNumber());
        movement.setExpiryDate(batch.getExpiryDate());

        movement.setUnitCost(
                request.getUnitCost() != null
                        ? request.getUnitCost()
                        : batch.getUnitCost()
        );

        movement.setPerformedBy(performedBy);
        movement.setNotes(request.getNotes());

        StockMovement savedMovement =
                stockMovementRepository.save(movement);

        inventoryService.syncInventory(
                warehouse.getId(),
                medicine.getId(),
                warehouse,
                medicine
        );

        return mapToResponse(savedMovement);
    }

    // PROCESS INCOMING MOVEMENT
    private void processIncomingMovement(
            StockMovementRequestDTO request,
            Warehouse warehouse,
            Medicine medicine
    ) {

        if (request.getBatchNumber() == null
                || request.getBatchNumber().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch number is required for incoming movements"
            );
        }

        MedicineBatch batch = medicineBatchRepository
                .findByWarehouseIdAndMedicineIdAndBatchNumberForUpdate(
                        warehouse.getId(),
                        medicine.getId(),
                        request.getBatchNumber()
                )
                .orElse(null);

        if (batch == null) {

            createNewBatch(request, warehouse, medicine);
            return;
        }

        if (batch.getStatus() == MedicineBatchStatus.EXPIRED
                || batch.getStatus() == MedicineBatchStatus.QUARANTINED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot add stock to an expired or quarantined batch"
            );
        }

        if (batch.getExpiryDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot add stock to an expired batch"
            );
        }

        if (request.getExpiryDate() != null
                && !request.getExpiryDate().equals(batch.getExpiryDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch expiry date does not match"
            );
        }

        if (request.getUnitCost() != null
                && request.getUnitCost().compareTo(batch.getUnitCost()) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch unit cost does not match"
            );
        }

        batch.setQuantity(
                batch.getQuantity() + request.getQuantity()
        );

        batch.setStatus(MedicineBatchStatus.AVAILABLE);

        updateAvailableQuantity(batch);

        medicineBatchRepository.save(batch);
    }

    // CREATE NEW MEDICINE BATCH
    private void createNewBatch(
            StockMovementRequestDTO request,
            Warehouse warehouse,
            Medicine medicine
    ) {

        if (request.getExpiryDate() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiry date is required when creating a new batch"
            );
        }

        if (request.getExpiryDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot receive an already expired batch"
            );
        }

        if (request.getUnitCost() == null
                || request.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unit cost is required when creating a new batch"
            );
        }

        MedicineBatch batch = new MedicineBatch();

        batch.setWarehouse(warehouse);
        batch.setMedicine(medicine);

        batch.setBatchNumber(request.getBatchNumber());
        batch.setExpiryDate(request.getExpiryDate());

        batch.setQuantity(request.getQuantity());
        batch.setReservedQuantity(0);
        batch.setAvailableQuantity(request.getQuantity());

        batch.setUnitCost(request.getUnitCost());

        batch.setReceivedDate(LocalDate.now());
        batch.setStatus(MedicineBatchStatus.AVAILABLE);

        batch.setNotes(request.getNotes());

        medicineBatchRepository.save(batch);
    }

    // PROCESS OUTGOING MOVEMENT
    private void processOutgoingMovement(
            StockMovementRequestDTO request,
            Warehouse warehouse,
            Medicine medicine
    ) {

        if (request.getBatchNumber() == null
                || request.getBatchNumber().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch number is required for outgoing movements"
            );
        }

        // This method now retrieves the batch with PESSIMISTIC_WRITE lock.
        MedicineBatch batch = getBatch(
                warehouse.getId(),
                medicine.getId(),
                request.getBatchNumber()
        );

        if (request.getExpiryDate() != null
                && !request.getExpiryDate().equals(batch.getExpiryDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch expiry date does not match"
            );
        }

        if (batch.getQuantity() - batch.getReservedQuantity()
                < request.getQuantity()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient available batch quantity"
            );
        }

        StockMovementType movementType = request.getMovementType();

        if (movementType == StockMovementType.EXPIRED) {

            if (!batch.getExpiryDate().isBefore(LocalDate.now())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Batch has not expired yet"
                );
            }

            batch.setQuantity(
                    batch.getQuantity() - request.getQuantity()
            );

            batch.setStatus(MedicineBatchStatus.EXPIRED);

        } else {

            if (batch.getExpiryDate().isBefore(LocalDate.now())
                    || batch.getStatus() == MedicineBatchStatus.EXPIRED) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot use an expired batch"
                );
            }

            if (movementType == StockMovementType.DAMAGED) {

                if (batch.getStatus() != MedicineBatchStatus.AVAILABLE
                        && batch.getStatus() != MedicineBatchStatus.QUARANTINED) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid batch status for damaged stock"
                    );
                }

            } else if (batch.getStatus() != MedicineBatchStatus.AVAILABLE) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Batch is not available for stock movement"
                );
            }

            batch.setQuantity(
                    batch.getQuantity() - request.getQuantity()
            );

            if (batch.getQuantity() == 0) {
                batch.setStatus(MedicineBatchStatus.DEPLETED);
            }
        }

        updateAvailableQuantity(batch);

        medicineBatchRepository.save(batch);
    }

    // DETERMINE INCOMING MOVEMENTS
    private boolean isIncomingMovement(StockMovementType type) {

        return switch (type) {
            case PURCHASE_RECEIPT,
                 TRANSFER_IN,
                 PATIENT_RETURN,
                 ADJUSTMENT_IN,
                 INITIAL_STOCK -> true;

            default -> false;
        };
    }

    // DETERMINE OUTGOING MOVEMENTS
    private boolean isOutgoingMovement(StockMovementType type) {

        return switch (type) {
            case DISPENSE,
                 TRANSFER_OUT,
                 RETURN_TO_SUPPLIER,
                 ADJUSTMENT_OUT,
                 EXPIRED,
                 DAMAGED -> true;

            default -> false;
        };
    }

    // UPDATE AVAILABLE QUANTITY
    private void updateAvailableQuantity(MedicineBatch batch) {

        if (batch.getStatus() == MedicineBatchStatus.AVAILABLE
                && !batch.getExpiryDate().isBefore(LocalDate.now())) {

            batch.setAvailableQuantity(
                    batch.getQuantity() - batch.getReservedQuantity()
            );

        } else {
            batch.setAvailableQuantity(0);
        }
    }

    // VALIDATE REQUEST
    private void validateRequest(StockMovementRequestDTO request) {

        if (request.getWarehouseId() == null
                || request.getWarehouseId() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid warehouse ID is required"
            );
        }

        if (request.getMedicineId() == null
                || request.getMedicineId() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid medicine ID is required"
            );
        }

        if (request.getQuantity() == null
                || request.getQuantity() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        if (request.getMovementType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movement type is required"
            );
        }

        if (request.getUnitCost() != null
                && request.getUnitCost().compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unit cost cannot be negative"
            );
        }
    }

    // GET BATCH WITH PESSIMISTIC WRITE LOCK
    private MedicineBatch getBatch(
            Integer warehouseId,
            Integer medicineId,
            String batchNumber
    ) {

        return medicineBatchRepository
                .findByWarehouseIdAndMedicineIdAndBatchNumberForUpdate(
                        warehouseId,
                        medicineId,
                        batchNumber
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Batch Not Found"
                ));
    }

    // GET WAREHOUSE
    private Warehouse getWarehouse(Integer id) {

        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Warehouse Not Found"
                ));
    }

    // GET MEDICINE
    private Medicine getMedicine(Integer id) {

        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public StockMovementResponseDTO getById(Integer id) {

        StockMovement movement = stockMovementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock Movement Not Found"
                ));

        return mapToResponse(movement);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getAll() {

        return stockMovementRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY WAREHOUSE
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getByWarehouseId(Integer warehouseId) {

        getWarehouse(warehouseId);

        return stockMovementRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY MEDICINE
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getByMedicineId(Integer medicineId) {

        getMedicine(medicineId);

        return stockMovementRepository.findByMedicineId(medicineId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY MOVEMENT TYPE
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getByMovementType(
            StockMovementType movementType
    ) {

        if (movementType == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movement type is required"
            );
        }

        return stockMovementRepository.findByMovementType(movementType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY REFERENCE
    @Transactional(readOnly = true)
    public List<StockMovementResponseDTO> getByReference(
            String referenceType,
            Integer referenceId
    ) {

        if (referenceType == null || referenceType.isBlank()
                || referenceId == null || referenceId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid reference type and ID are required"
            );
        }

        return stockMovementRepository
                .findByReferenceTypeAndReferenceId(
                        referenceType,
                        referenceId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // MAP TO RESPONSE DTO
    private StockMovementResponseDTO mapToResponse(StockMovement movement) {

        StockMovementResponseDTO response = new StockMovementResponseDTO();

        response.setId(movement.getId());

        response.setWarehouseId(movement.getWarehouse().getId());
        response.setWarehouseName(movement.getWarehouse().getName());

        response.setMedicineId(movement.getMedicine().getId());
        response.setMedicineName(movement.getMedicine().getName());

        response.setMovementType(movement.getMovementType());
        response.setQuantity(movement.getQuantity());

        response.setReferenceType(movement.getReferenceType());
        response.setReferenceId(movement.getReferenceId());

        response.setBatchNumber(movement.getBatchNumber());
        response.setExpiryDate(movement.getExpiryDate());

        response.setUnitCost(movement.getUnitCost());
        response.setMovementDate(movement.getMovementDate());

        if (movement.getPerformedBy() != null) {
            response.setPerformedById(movement.getPerformedBy().getId());
            response.setPerformedByName(movement.getPerformedBy().getName());
        }

        response.setNotes(movement.getNotes());
        response.setCreatedAt(movement.getCreatedAt());

        return response;
    }
}
