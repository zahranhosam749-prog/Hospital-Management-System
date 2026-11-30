
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.*;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class StockTransferService {

    private final StockTransferRepository stockTransferRepository;
    private final StockTransferItemRepository stockTransferItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final UserRepository userRepository;
    private final StockMovementService stockMovementService;
    private final StockTransferReceiptRepository stockTransferReceiptRepository;
    private final StockMovementRepository stockMovementRepository;

    public StockTransferService(
            StockTransferRepository stockTransferRepository,
            StockTransferItemRepository stockTransferItemRepository,
            WarehouseRepository warehouseRepository,
            MedicineRepository medicineRepository,
            MedicineBatchRepository medicineBatchRepository,
            UserRepository userRepository,
            StockMovementService stockMovementService,
            StockTransferReceiptRepository stockTransferReceiptRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.stockTransferRepository = stockTransferRepository;
        this.stockTransferItemRepository = stockTransferItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.medicineRepository = medicineRepository;
        this.medicineBatchRepository = medicineBatchRepository;
        this.userRepository = userRepository;
        this.stockMovementService = stockMovementService;
        this.stockTransferReceiptRepository = stockTransferReceiptRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // CREATE STOCK TRANSFER
    public StockTransferResponseDTO create(StockTransferRequestDTO request) {

        validateTransferRequest(request);

        Warehouse sourceWarehouse =
                getWarehouse(request.getSourceWarehouseId());

        Warehouse destinationWarehouse =
                getWarehouse(request.getDestinationWarehouseId());

        if (sourceWarehouse.getId().equals(destinationWarehouse.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Source and destination warehouses must be different"
            );
        }

        StockTransfer transfer = new StockTransfer();

        transfer.setTransferNumber(request.getTransferNumber().trim());
        transfer.setSourceWarehouse(sourceWarehouse);
        transfer.setDestinationWarehouse(destinationWarehouse);
        transfer.setStatus(StockTransferStatus.DRAFT);
        transfer.setNotes(request.getNotes());

        if (request.getRequestedById() != null) {
            transfer.setRequestedBy(getUser(request.getRequestedById()));
        }

        return mapToResponse(stockTransferRepository.save(transfer));
    }

    // ADD ITEM TO TRANSFER
    public StockTransferItemResponseDTO addItem(
            StockTransferItemRequestDTO request
    ) {

        StockTransfer transfer = getTransfer(request.getStockTransferId());

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Items can only be added to DRAFT transfers"
            );
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        if (request.getBatchNumber() == null
                || request.getBatchNumber().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch number is required"
            );
        }

        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        boolean duplicate = stockTransferItemRepository
                .findByStockTransferId(transfer.getId())
                .stream()
                .anyMatch(item ->
                        item.getMedicine().getId().equals(medicine.getId())
                                && item.getBatchNumber().equals(
                                request.getBatchNumber()
                        )
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This medicine batch already exists in the transfer"
            );
        }

        MedicineBatch batch = getSourceBatch(
                transfer,
                medicine.getId(),
                request.getBatchNumber()
        );

        if (batch.getStatus() != MedicineBatchStatus.AVAILABLE
                || batch.getExpiryDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Medicine batch is not available"
            );
        }

        if (batch.getAvailableQuantity() < request.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient available batch quantity"
            );
        }

        if (request.getExpiryDate() != null
                && !request.getExpiryDate().equals(batch.getExpiryDate())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Batch expiry date does not match"
            );
        }

        StockTransferItem item = new StockTransferItem();

        item.setStockTransfer(transfer);
        item.setMedicine(medicine);
        item.setQuantity(request.getQuantity());
        item.setReceivedQuantity(0);
        item.setBatchNumber(batch.getBatchNumber());
        item.setExpiryDate(batch.getExpiryDate());
        item.setNotes(request.getNotes());

        return mapItemToResponse(
                stockTransferItemRepository.save(item)
        );
    }

    // SUBMIT TRANSFER FOR APPROVAL
    public StockTransferResponseDTO submitForApproval(Integer id) {

        StockTransfer transfer = getTransfer(id);

        if (transfer.getStatus() != StockTransferStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only DRAFT transfers can be submitted"
            );
        }

        if (stockTransferItemRepository
                .findByStockTransferId(id).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot submit an empty transfer"
            );
        }

        transfer.setStatus(StockTransferStatus.PENDING);

        return mapToResponse(stockTransferRepository.save(transfer));
    }

    // APPROVE TRANSFER
    public StockTransferResponseDTO approve(
            Integer id,
            Integer approvedById
    ) {

        StockTransfer transfer = getTransfer(id);

        if (transfer.getStatus() != StockTransferStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PENDING transfers can be approved"
            );
        }

        User approvedBy = getUser(approvedById);

        transfer.setApprovedBy(approvedBy);
        transfer.setStatus(StockTransferStatus.APPROVED);

        return mapToResponse(stockTransferRepository.save(transfer));
    }

    // DISPATCH TRANSFER
    public StockTransferResponseDTO dispatch(
            Integer id,
            Integer performedById
    ) {

        StockTransfer transfer = stockTransferRepository
                .findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock transfer not found"
                ));

        if (transfer.getStatus() != StockTransferStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only APPROVED transfers can be dispatched"
            );
        }

        List<StockTransferItem> items =
                stockTransferItemRepository.findByStockTransferId(id);

        if (items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot dispatch a transfer without items"
            );
        }

        User performedBy = getUser(performedById);

        for (StockTransferItem item : items) {

            MedicineBatch batch = getSourceBatch(
                    transfer,
                    item.getMedicine().getId(),
                    item.getBatchNumber()
            );

            if (batch.getStatus() != MedicineBatchStatus.AVAILABLE) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Batch is not available for transfer"
                );
            }

            int availableQuantity = batch.getAvailableQuantity();

            if (availableQuantity < item.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient available quantity for medicine: "
                                + item.getMedicine().getName()
                );
            }

            StockMovementRequestDTO movement =
                    new StockMovementRequestDTO();

            movement.setWarehouseId(
                    transfer.getSourceWarehouse().getId()
            );

            movement.setMedicineId(item.getMedicine().getId());
            movement.setMovementType(StockMovementType.TRANSFER_OUT);
            movement.setQuantity(item.getQuantity());
            movement.setReferenceType("STOCK_TRANSFER");
            movement.setReferenceId(transfer.getId());
            movement.setBatchNumber(item.getBatchNumber());
            movement.setExpiryDate(batch.getExpiryDate());
            movement.setUnitCost(batch.getUnitCost());

            movement.setNotes(
                    "Stock transfer dispatch: "
                            + transfer.getTransferNumber()
            );

            stockMovementService.create(movement);
        }

        transfer.setStatus(StockTransferStatus.IN_TRANSIT);

        return mapToResponse(
                stockTransferRepository.save(transfer)
        );
    }

    // RECEIVE TRANSFER ITEM WITH IDEMPOTENCY
    public StockTransferItemResponseDTO receiveItem(
            Integer transferId,
            Integer itemId,
            StockTransferReceiptRequestDTO request
    ) {

        if (request == null
                || request.getReceivedQuantity() == null
                || request.getReceivedQuantity() <= 0
                || request.getIdempotencyKey() == null
                || request.getIdempotencyKey().isBlank()
                || request.getIdempotencyKey().trim().length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid receipt quantity and idempotency key are required"
            );
        }

        // Lock transfer
        StockTransfer transfer = stockTransferRepository
                .findByIdForUpdate(transferId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock Transfer Not Found"
                ));

        // Lock transfer item
        StockTransferItem item = stockTransferItemRepository
                .findByIdForUpdate(itemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock Transfer Item Not Found"
                ));

        if (!item.getStockTransfer().getId().equals(transferId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item does not belong to this transfer"
            );
        }

        String idempotencyKey = request.getIdempotencyKey().trim();
        Integer receivedQuantity = request.getReceivedQuantity();

        // CHECK PREVIOUS RECEIPT BEFORE CHECKING TRANSFER STATUS
        var existingReceipt = stockTransferReceiptRepository
                .findByIdempotencyKey(idempotencyKey);

        if (existingReceipt.isPresent()) {

            StockTransferReceipt previousReceipt = existingReceipt.get();

            boolean sameRequest =
                    previousReceipt.getStockTransferItem().getId().equals(itemId)
                            && previousReceipt.getQuantity().equals(receivedQuantity);

            if (!sameRequest) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key was already used with different receipt data"
                );
            }

            return mapItemToResponse(
                    previousReceipt.getStockTransferItem()
            );
        }

        // CHECK TRANSFER STATUS
        if (transfer.getStatus() != StockTransferStatus.IN_TRANSIT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer is not IN_TRANSIT"
            );
        }

        int alreadyReceived = item.getReceivedQuantity() != null
                ? item.getReceivedQuantity()
                : 0;

        int remainingQuantity = item.getQuantity() - alreadyReceived;

        if (remainingQuantity <= 0 || receivedQuantity > remainingQuantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Received quantity exceeds remaining quantity"
            );
        }

        // GET AUTHENTICATED USER FROM JWT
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

        User receivedBy = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"
                ));

        // GET ORIGINAL BATCH FROM SOURCE WAREHOUSE
        MedicineBatch sourceBatch = getSourceBatch(
                transfer,
                item.getMedicine().getId(),
                item.getBatchNumber()
        );

        // CREATE INCOMING STOCK MOVEMENT
        StockMovementRequestDTO movementRequest =
                new StockMovementRequestDTO();

        movementRequest.setWarehouseId(
                transfer.getDestinationWarehouse().getId()
        );

        movementRequest.setMedicineId(item.getMedicine().getId());
        movementRequest.setMovementType(StockMovementType.TRANSFER_IN);
        movementRequest.setQuantity(receivedQuantity);
        movementRequest.setReferenceType("STOCK_TRANSFER");
        movementRequest.setReferenceId(transfer.getId());
        movementRequest.setBatchNumber(item.getBatchNumber());
        movementRequest.setExpiryDate(sourceBatch.getExpiryDate());
        movementRequest.setUnitCost(sourceBatch.getUnitCost());

        movementRequest.setNotes(
                "Transfer receipt: " + transfer.getTransferNumber()
        );

        StockMovementResponseDTO movementResponse =
                stockMovementService.create(movementRequest);

        // GET SAVED STOCK MOVEMENT
        StockMovement savedMovement = stockMovementRepository
                .findById(movementResponse.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Stock movement could not be found after creation"
                ));

        // SAVE RECEIPT RECORD
        StockTransferReceipt receipt = new StockTransferReceipt();

        receipt.setStockTransferItem(item);
        receipt.setStockMovement(savedMovement);
        receipt.setReceivedBy(receivedBy);
        receipt.setQuantity(receivedQuantity);
        receipt.setIdempotencyKey(idempotencyKey);

        stockTransferReceiptRepository.save(receipt);

        // UPDATE RECEIVED QUANTITY
        item.setReceivedQuantity(alreadyReceived + receivedQuantity);

        StockTransferItem savedItem =
                stockTransferItemRepository.save(item);

        // CHECK IF ALL ITEMS ARE RECEIVED
        List<StockTransferItem> allItems =
                stockTransferItemRepository.findByStockTransferId(transferId);

        boolean allReceived = allItems.stream().allMatch(currentItem -> {

            int currentReceived = currentItem.getReceivedQuantity() != null
                    ? currentItem.getReceivedQuantity()
                    : 0;

            return currentReceived >= currentItem.getQuantity();
        });

        if (allReceived) {
            transfer.setStatus(StockTransferStatus.RECEIVED);
            transfer.setReceivedBy(receivedBy);
            transfer.setReceivedDate(LocalDateTime.now());

            stockTransferRepository.save(transfer);
        }

        return mapItemToResponse(savedItem);
    }

    // CANCEL TRANSFER
    public StockTransferResponseDTO cancel(Integer id) {

        StockTransfer transfer = getTransfer(id);

        if (transfer.getStatus() == StockTransferStatus.IN_TRANSIT
                || transfer.getStatus() == StockTransferStatus.RECEIVED
                || transfer.getStatus() == StockTransferStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This transfer cannot be cancelled"
            );
        }

        transfer.setStatus(StockTransferStatus.CANCELLED);

        return mapToResponse(stockTransferRepository.save(transfer));
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public StockTransferResponseDTO getById(Integer id) {

        return mapToResponse(getTransfer(id));
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<StockTransferResponseDTO> getAll() {

        return stockTransferRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET ITEMS BY TRANSFER
    @Transactional(readOnly = true)
    public List<StockTransferItemResponseDTO> getItems(Integer transferId) {

        getTransfer(transferId);

        return stockTransferItemRepository
                .findByStockTransferId(transferId)
                .stream()
                .map(this::mapItemToResponse)
                .toList();
    }

    // VALIDATE REQUEST
    private void validateTransferRequest(
            StockTransferRequestDTO request
    ) {

        if (request == null
                || request.getTransferNumber() == null
                || request.getTransferNumber().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer number is required"
            );
        }

        if (stockTransferRepository.existsByTransferNumber(
                request.getTransferNumber().trim()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer number already exists"
            );
        }

        if (request.getSourceWarehouseId() == null
                || request.getDestinationWarehouseId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Source and destination warehouses are required"
            );
        }
    }

    // GET TRANSFER
    private StockTransfer getTransfer(Integer id) {

        return stockTransferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Stock Transfer Not Found"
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

    // GET USER
    private User getUser(Integer id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User Not Found"
                ));
    }

    // GET SOURCE BATCH
    private MedicineBatch getSourceBatch(
            StockTransfer transfer,
            Integer medicineId,
            String batchNumber
    ) {

        return medicineBatchRepository
                .findByWarehouseIdAndMedicineIdAndBatchNumber(
                        transfer.getSourceWarehouse().getId(),
                        medicineId,
                        batchNumber
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Source medicine batch not found"
                ));
    }

    // MAP TRANSFER TO RESPONSE
    private StockTransferResponseDTO mapToResponse(
            StockTransfer transfer
    ) {

        StockTransferResponseDTO response =
                new StockTransferResponseDTO();

        response.setId(transfer.getId());
        response.setTransferNumber(transfer.getTransferNumber());

        response.setSourceWarehouseId(
                transfer.getSourceWarehouse().getId()
        );

        response.setSourceWarehouseName(
                transfer.getSourceWarehouse().getName()
        );

        response.setDestinationWarehouseId(
                transfer.getDestinationWarehouse().getId()
        );

        response.setDestinationWarehouseName(
                transfer.getDestinationWarehouse().getName()
        );

        response.setTransferDate(transfer.getTransferDate());
        response.setStatus(transfer.getStatus());

        if (transfer.getRequestedBy() != null) {
            response.setRequestedById(
                    transfer.getRequestedBy().getId()
            );

            response.setRequestedByName(
                    transfer.getRequestedBy().getName()
            );
        }

        if (transfer.getApprovedBy() != null) {
            response.setApprovedById(
                    transfer.getApprovedBy().getId()
            );

            response.setApprovedByName(
                    transfer.getApprovedBy().getName()
            );
        }

        if (transfer.getReceivedBy() != null) {
            response.setReceivedById(
                    transfer.getReceivedBy().getId()
            );

            response.setReceivedByName(
                    transfer.getReceivedBy().getName()
            );
        }

        response.setReceivedDate(transfer.getReceivedDate());
        response.setNotes(transfer.getNotes());
        response.setCreatedAt(transfer.getCreatedAt());
        response.setUpdatedAt(transfer.getUpdatedAt());

        return response;
    }

    // MAP ITEM TO RESPONSE
    private StockTransferItemResponseDTO mapItemToResponse(
            StockTransferItem item
    ) {

        StockTransferItemResponseDTO response =
                new StockTransferItemResponseDTO();

        response.setId(item.getId());

        response.setStockTransferId(
                item.getStockTransfer().getId()
        );

        response.setTransferNumber(
                item.getStockTransfer().getTransferNumber()
        );

        response.setMedicineId(item.getMedicine().getId());
        response.setMedicineName(item.getMedicine().getName());

        response.setQuantity(item.getQuantity());
        response.setReceivedQuantity(item.getReceivedQuantity());

        response.setBatchNumber(item.getBatchNumber());
        response.setExpiryDate(item.getExpiryDate());

        response.setNotes(item.getNotes());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());

        return response;
    }
}
