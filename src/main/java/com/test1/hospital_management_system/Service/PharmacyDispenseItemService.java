
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PharmacyDispenseItemRequestDTO;
import com.test1.hospital_management_system.DTO.PharmacyDispenseItemResponseDTO;
import com.test1.hospital_management_system.DTO.StockMovementRequestDTO;
import com.test1.hospital_management_system.DTO.StockMovementResponseDTO;

import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class PharmacyDispenseItemService {

    private final PharmacyDispenseItemRepository itemRepository;
    private final PharmacyDispenseRepository dispenseRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final MedicineBatchRepository medicineBatchRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockMovementService stockMovementService;

    // CREATE DISPENSE ITEM
    public List<PharmacyDispenseItemResponseDTO> createItem(
            Integer dispenseId,
            PharmacyDispenseItemRequestDTO request
    ) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dispense item request is required"
            );
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        if (request.getPrescriptionItemId() == null
                || request.getPrescriptionItemId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid prescription item ID is required"
            );
        }

        if (request.getIdempotencyKey() == null
                || request.getIdempotencyKey().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency key is required"
            );
        }

        String idempotencyPrefix =
                request.getIdempotencyKey().trim() + "::";

        // Lock dispense
        PharmacyDispense dispense = dispenseRepository
                .findByIdForUpdate(dispenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense not found"
                ));

        if (dispense.getPrescription() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prescription is required for dispensing prescription items"
            );
        }

        // Lock prescription item
        PrescriptionItem prescriptionItem = prescriptionItemRepository
                .findByIdForUpdate(request.getPrescriptionItemId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prescription item not found"
                ));

        // Validate prescription ownership
        if (!Objects.equals(
                prescriptionItem.getPrescription().getId(),
                dispense.getPrescription().getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prescription item does not belong to this dispense prescription"
            );
        }

        // Validate patient
        if (!Objects.equals(
                prescriptionItem.getPrescription().getPatient().getId(),
                dispense.getPatient().getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prescription patient does not match dispense patient"
            );
        }

        // Check idempotency before checking dispense status.
        // This allows safe retries even after completing the dispense.
        List<PharmacyDispenseItem> previousItems =
                itemRepository.findByIdempotencyKeyStartingWith(
                        idempotencyPrefix
                );

        if (!previousItems.isEmpty()) {

            boolean sameOperation = previousItems.stream().allMatch(item ->
                    Objects.equals(
                            item.getPharmacyDispense().getId(),
                            dispenseId
                    )
                            && Objects.equals(
                            item.getPrescriptionItem().getId(),
                            prescriptionItem.getId()
                    )
            );

            int previousQuantity = previousItems.stream()
                    .mapToInt(PharmacyDispenseItem::getQuantity)
                    .sum();

            if (!sameOperation
                    || previousQuantity != request.getQuantity()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key was already used for another operation"
                );
            }

            return previousItems.stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        // Prevent adding new items to closed dispenses
        if (dispense.getStatus() == PharmacyDispenseStatus.CANCELLED
                || dispense.getStatus() == PharmacyDispenseStatus.DISPENSED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This dispense cannot accept more items"
            );
        }

        // Check total prescribed quantity
        Long totalDispensed =
                itemRepository.getTotalDispensedQuantity(
                        prescriptionItem.getId()
                );

        int alreadyDispensed = totalDispensed == null
                ? 0
                : totalDispensed.intValue();

        int prescribedQuantity = prescriptionItem.getQuantity() == null
                ? 0
                : prescriptionItem.getQuantity();

        int remainingQuantity = prescribedQuantity - alreadyDispensed;

        if (request.getQuantity() > remainingQuantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity exceeds remaining prescribed quantity: "
                            + remainingQuantity
            );
        }

        // Get available batches using FEFO
        List<MedicineBatch> batches =
                medicineBatchRepository.findAvailableBatchesByFEFO(
                        dispense.getWarehouse().getId(),
                        prescriptionItem.getMedicine().getId(),
                        MedicineBatchStatus.AVAILABLE,
                        LocalDate.now()
                );

        if (batches.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No available batches for this medicine in the selected warehouse"
            );
        }

        // Calculate available stock
        int totalAvailable = batches.stream()
                .mapToInt(this::getBatchAvailableQuantity)
                .sum();

        if (totalAvailable < request.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock. Available quantity: " + totalAvailable
            );
        }

        int remainingToDispense = request.getQuantity();

        // Dispense using FEFO
        for (MedicineBatch batch : batches) {

            if (remainingToDispense <= 0) {
                break;
            }

            int batchAvailable = getBatchAvailableQuantity(batch);

            if (batchAvailable <= 0) {
                continue;
            }

            int quantityToDispense =
                    Math.min(remainingToDispense, batchAvailable);

            // Create stock movement request
            StockMovementRequestDTO movementRequest =
                    new StockMovementRequestDTO();

            movementRequest.setWarehouseId(
                    dispense.getWarehouse().getId()
            );

            movementRequest.setMedicineId(
                    prescriptionItem.getMedicine().getId()
            );

            movementRequest.setMovementType(
                    StockMovementType.DISPENSE
            );

            movementRequest.setQuantity(quantityToDispense);

            movementRequest.setReferenceType("PHARMACY_DISPENSE");
            movementRequest.setReferenceId(dispense.getId());

            movementRequest.setBatchNumber(batch.getBatchNumber());
            movementRequest.setExpiryDate(batch.getExpiryDate());
            movementRequest.setUnitCost(batch.getUnitCost());

            movementRequest.setNotes(
                    "Pharmacy dispense #" + dispense.getId()
            );

            // Deduct stock through StockMovementService
            StockMovementResponseDTO movementResponse =
                    stockMovementService.create(movementRequest);

            StockMovement movement = stockMovementRepository
                    .findById(movementResponse.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Stock movement could not be retrieved"
                    ));

            // Save dispense item
            PharmacyDispenseItem dispenseItem =
                    new PharmacyDispenseItem();

            dispenseItem.setPharmacyDispense(dispense);
            dispenseItem.setPrescriptionItem(prescriptionItem);
            dispenseItem.setMedicineBatch(batch);
            dispenseItem.setStockMovement(movement);
            dispenseItem.setQuantity(quantityToDispense);

            dispenseItem.setIdempotencyKey(
                    idempotencyPrefix + batch.getId()
            );

            itemRepository.saveAndFlush(dispenseItem);

            remainingToDispense -= quantityToDispense;
        }

        if (remainingToDispense > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Could not fulfill the requested quantity"
            );
        }

        // Mark this dispense as partially dispensed.
        // It will become DISPENSED only through completeDispense().
        dispense.setStatus(PharmacyDispenseStatus.PARTIALLY_DISPENSED);
        dispenseRepository.save(dispense);

        return itemRepository.findByPharmacyDispenseId(dispenseId)
                .stream()
                .filter(item -> Objects.equals(
                        item.getPrescriptionItem().getId(),
                        prescriptionItem.getId()
                ))
                .map(this::mapToResponse)
                .toList();
    }

    // COMPLETE DISPENSE
    public void completeDispense(Integer dispenseId) {

        PharmacyDispense dispense = dispenseRepository
                .findByIdForUpdate(dispenseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense not found"
                ));

        if (dispense.getStatus() == PharmacyDispenseStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelled dispense cannot be completed"
            );
        }

        if (dispense.getStatus() == PharmacyDispenseStatus.DISPENSED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dispense is already completed"
            );
        }

        List<PharmacyDispenseItem> items =
                itemRepository.findByPharmacyDispenseId(dispenseId);

        if (items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot complete a dispense without items"
            );
        }

        dispense.setStatus(PharmacyDispenseStatus.DISPENSED);
        dispenseRepository.save(dispense);
    }

    // GET ITEM BY ID
    @Transactional(readOnly = true)
    public PharmacyDispenseItemResponseDTO getItemById(Integer id) {

        PharmacyDispenseItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense item not found"
                ));

        return mapToResponse(item);
    }

    // GET ITEMS BY DISPENSE
    @Transactional(readOnly = true)
    public List<PharmacyDispenseItemResponseDTO> getItemsByDispense(
            Integer dispenseId
    ) {

        return itemRepository.findByPharmacyDispenseId(dispenseId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET ITEMS BY PRESCRIPTION ITEM
    @Transactional(readOnly = true)
    public List<PharmacyDispenseItemResponseDTO> getItemsByPrescriptionItem(
            Integer prescriptionItemId
    ) {

        return itemRepository.findByPrescriptionItemId(prescriptionItemId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET ITEMS BY BATCH
    @Transactional(readOnly = true)
    public List<PharmacyDispenseItemResponseDTO> getItemsByBatch(
            Integer batchId
    ) {

        return itemRepository.findByMedicineBatchId(batchId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET AVAILABLE QUANTITY IN BATCH
    private int getBatchAvailableQuantity(MedicineBatch batch) {

        Integer available = batch.getAvailableQuantity();

        if (available != null) {
            return Math.max(0, available);
        }

        int quantity = batch.getQuantity() == null
                ? 0
                : batch.getQuantity();

        int reserved = batch.getReservedQuantity() == null
                ? 0
                : batch.getReservedQuantity();

        return Math.max(0, quantity - reserved);
    }

    // MAP TO RESPONSE DTO
    private PharmacyDispenseItemResponseDTO mapToResponse(
            PharmacyDispenseItem item
    ) {

        PharmacyDispenseItemResponseDTO response =
                new PharmacyDispenseItemResponseDTO();

        response.setId(item.getId());

        response.setPharmacyDispenseId(
                item.getPharmacyDispense().getId()
        );

        response.setPrescriptionItemId(
                item.getPrescriptionItem().getId()
        );

        response.setMedicineId(
                item.getPrescriptionItem().getMedicine().getId()
        );

        response.setMedicineName(
                item.getPrescriptionItem().getMedicine().getName()
        );

        response.setMedicineBatchId(
                item.getMedicineBatch().getId()
        );

        response.setBatchNumber(
                item.getMedicineBatch().getBatchNumber()
        );

        response.setExpiryDate(
                item.getMedicineBatch().getExpiryDate()
        );

        response.setStockMovementId(
                item.getStockMovement().getId()
        );

        response.setQuantity(item.getQuantity());
        response.setCreatedAt(item.getCreatedAt());

        return response;
    }
}
