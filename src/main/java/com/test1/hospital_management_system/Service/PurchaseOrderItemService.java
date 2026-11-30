
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PurchaseOrderItemRequestDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderItemResponseDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderReceiptRequestDTO;
import com.test1.hospital_management_system.DTO.StockMovementRequestDTO;
import com.test1.hospital_management_system.DTO.StockMovementResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PurchaseOrderItemService {

    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final MedicineRepository medicineRepository;
    private final PurchaseOrderReceiptRepository purchaseOrderReceiptRepository;
    private final StockMovementRepository stockMovementRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final StockMovementService stockMovementService;

    public PurchaseOrderItemService(
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            MedicineRepository medicineRepository,
            PurchaseOrderReceiptRepository purchaseOrderReceiptRepository,
            StockMovementRepository stockMovementRepository,
            WarehouseRepository warehouseRepository,
            UserRepository userRepository,
            StockMovementService stockMovementService
    ) {
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.medicineRepository = medicineRepository;
        this.purchaseOrderReceiptRepository = purchaseOrderReceiptRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.warehouseRepository = warehouseRepository;
        this.userRepository = userRepository;
        this.stockMovementService = stockMovementService;
    }

    public PurchaseOrderItemResponseDTO createItem(
            PurchaseOrderItemRequestDTO dto
    ) {
        PurchaseOrder purchaseOrder =
                findPurchaseOrder(dto.getPurchaseOrderId());

        checkOrderEditable(purchaseOrder);

        Medicine medicine = findMedicine(dto.getMedicineId());

        if (purchaseOrderItemRepository
                .existsByPurchaseOrderIdAndMedicineId(
                        purchaseOrder.getId(),
                        medicine.getId()
                )) {
            throw new RuntimeException(
                    "This medicine already exists in this purchase order"
            );
        }

        PurchaseOrderItem item = new PurchaseOrderItem();

        item.setPurchaseOrder(purchaseOrder);
        item.setMedicine(medicine);

        updateItemData(item, dto);

        item.setReceivedQuantity(0);
        item.setTotalAmount(calculateItemTotal(item));

        PurchaseOrderItem savedItem =
                purchaseOrderItemRepository.save(item);

        updatePurchaseOrderTotal(purchaseOrder);

        return mapToResponse(savedItem);
    }

    public PurchaseOrderItemResponseDTO updateItem(
            Integer id,
            PurchaseOrderItemRequestDTO dto
    ) {
        PurchaseOrderItem item = findItem(id);

        PurchaseOrder purchaseOrder = item.getPurchaseOrder();

        checkOrderEditable(purchaseOrder);

        if (!purchaseOrder.getId().equals(dto.getPurchaseOrderId())) {
            throw new RuntimeException(
                    "Cannot move item to another purchase order"
            );
        }

        Medicine medicine = findMedicine(dto.getMedicineId());

        if (!item.getMedicine().getId().equals(medicine.getId())
                && purchaseOrderItemRepository
                .existsByPurchaseOrderIdAndMedicineId(
                        purchaseOrder.getId(),
                        medicine.getId()
                )) {
            throw new RuntimeException(
                    "This medicine already exists in this purchase order"
            );
        }

        updateItemData(item, dto);
        item.setTotalAmount(calculateItemTotal(item));

        PurchaseOrderItem updatedItem =
                purchaseOrderItemRepository.save(item);

        updatePurchaseOrderTotal(purchaseOrder);

        return mapToResponse(updatedItem);
    }

    @Transactional(readOnly = true)
    public PurchaseOrderItemResponseDTO getItemById(Integer id) {
        return mapToResponse(findItem(id));
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderItemResponseDTO> getAllItems() {
        return purchaseOrderItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderItemResponseDTO> getItemsByPurchaseOrder(
            Integer purchaseOrderId
    ) {
        findPurchaseOrder(purchaseOrderId);

        return purchaseOrderItemRepository
                .findByPurchaseOrderId(purchaseOrderId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderItemResponseDTO> getItemsByMedicine(
            Integer medicineId
    ) {
        findMedicine(medicineId);

        return purchaseOrderItemRepository
                .findByMedicineId(medicineId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PurchaseOrderItemResponseDTO receiveItem(
            Integer itemId,
            PurchaseOrderReceiptRequestDTO dto
    ) {
        PurchaseOrderItem item = purchaseOrderItemRepository
                .findByIdForUpdate(itemId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Purchase order item not found"
                        )
                );

        // Check idempotency before remaining quantity validation.
        // This prevents duplicate stock movements on request retries.
        PurchaseOrderReceipt existingReceipt =
                purchaseOrderReceiptRepository
                        .findByIdempotencyKey(dto.getIdempotencyKey())
                        .orElse(null);

        if (existingReceipt != null) {
            boolean sameRequest =
                    existingReceipt.getPurchaseOrderItem().getId().equals(itemId)
                            && existingReceipt.getWarehouse().getId()
                            .equals(dto.getWarehouseId())
                            && existingReceipt.getQuantity().equals(dto.getQuantity())
                            && existingReceipt.getBatchNumber()
                            .equals(dto.getBatchNumber())
                            && existingReceipt.getExpiryDate()
                            .equals(dto.getExpiryDate());

            if (!sameRequest) {
                throw new RuntimeException(
                        "Idempotency key was already used for another receipt"
                );
            }

            return mapToResponse(item);
        }

        PurchaseOrder order = item.getPurchaseOrder();

        if (order.getStatus() != PurchaseOrderStatus.ORDERED
                && order.getStatus()
                != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new RuntimeException(
                    "Only ORDERED or PARTIALLY_RECEIVED orders can receive items"
            );
        }

        int remainingQuantity =
                item.getQuantity() - item.getReceivedQuantity();

        if (dto.getQuantity() > remainingQuantity) {
            throw new RuntimeException(
                    "Received quantity cannot exceed remaining quantity: "
                            + remainingQuantity
            );
        }

        Warehouse warehouse = warehouseRepository
                .findById(dto.getWarehouseId())
                .orElseThrow(() ->
                        new RuntimeException("Warehouse not found")
                );

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new RuntimeException(
                    "Authenticated user not found"
            );
        }

        User receivedBy = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Receiving user not found")
                );

        StockMovementRequestDTO movementRequest =
                new StockMovementRequestDTO();

        movementRequest.setWarehouseId(warehouse.getId());
        movementRequest.setMedicineId(item.getMedicine().getId());
        movementRequest.setMovementType(
                StockMovementType.PURCHASE_RECEIPT
        );
        movementRequest.setQuantity(dto.getQuantity());
        movementRequest.setReferenceType("PURCHASE_ORDER");
        movementRequest.setReferenceId(order.getId());
        movementRequest.setBatchNumber(dto.getBatchNumber());
        movementRequest.setExpiryDate(dto.getExpiryDate());
        movementRequest.setUnitCost(item.getUnitPrice());
        movementRequest.setNotes(dto.getNotes());

        StockMovementResponseDTO movementResponse =
                stockMovementService.create(movementRequest);

        StockMovement stockMovement = stockMovementRepository
                .findById(movementResponse.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Stock movement could not be retrieved"
                        )
                );

        PurchaseOrderReceipt receipt = new PurchaseOrderReceipt();

        receipt.setPurchaseOrderItem(item);
        receipt.setWarehouse(warehouse);
        receipt.setStockMovement(stockMovement);
        receipt.setReceivedBy(receivedBy);
        receipt.setQuantity(dto.getQuantity());
        receipt.setBatchNumber(dto.getBatchNumber());
        receipt.setExpiryDate(dto.getExpiryDate());
        receipt.setNotes(dto.getNotes());
        receipt.setIdempotencyKey(dto.getIdempotencyKey());

        purchaseOrderReceiptRepository.save(receipt);

        item.setReceivedQuantity(
                item.getReceivedQuantity() + dto.getQuantity()
        );

        purchaseOrderItemRepository.save(item);

        List<PurchaseOrderItem> orderItems =
                purchaseOrderItemRepository
                        .findByPurchaseOrderId(order.getId());

        boolean allReceived = orderItems.stream()
                .allMatch(orderItem ->
                        orderItem.getReceivedQuantity()
                                >= orderItem.getQuantity()
                );

        order.setStatus(
                allReceived
                        ? PurchaseOrderStatus.RECEIVED
                        : PurchaseOrderStatus.PARTIALLY_RECEIVED
        );

        purchaseOrderRepository.save(order);

        return mapToResponse(item);
    }

    public void deleteItem(Integer id) {
        PurchaseOrderItem item = findItem(id);

        PurchaseOrder purchaseOrder = item.getPurchaseOrder();

        checkOrderEditable(purchaseOrder);

        purchaseOrderItemRepository.delete(item);

        updatePurchaseOrderTotal(purchaseOrder);
    }

    private void updateItemData(
            PurchaseOrderItem item,
            PurchaseOrderItemRequestDTO dto
    ) {
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());

        item.setDiscountAmount(
                dto.getDiscountAmount() != null
                        ? dto.getDiscountAmount()
                        : BigDecimal.ZERO
        );

        item.setTaxAmount(
                dto.getTaxAmount() != null
                        ? dto.getTaxAmount()
                        : BigDecimal.ZERO
        );

        item.setExpiryDate(dto.getExpiryDate());
        item.setBatchNumber(dto.getBatchNumber());
        item.setNotes(dto.getNotes());
    }

    private BigDecimal calculateItemTotal(PurchaseOrderItem item) {
        BigDecimal grossAmount = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        if (item.getDiscountAmount().compareTo(grossAmount) > 0) {
            throw new RuntimeException(
                    "Item discount cannot exceed item gross amount"
            );
        }

        return grossAmount
                .subtract(item.getDiscountAmount())
                .add(item.getTaxAmount());
    }

    private void updatePurchaseOrderTotal(
            PurchaseOrder purchaseOrder
    ) {
        List<PurchaseOrderItem> items =
                purchaseOrderItemRepository
                        .findByPurchaseOrderId(purchaseOrder.getId());

        BigDecimal subtotal = items.stream()
                .map(PurchaseOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (purchaseOrder.getDiscountAmount()
                .compareTo(subtotal) > 0) {
            throw new RuntimeException(
                    "Purchase order discount cannot exceed subtotal"
            );
        }

        BigDecimal total = subtotal
                .subtract(purchaseOrder.getDiscountAmount())
                .add(purchaseOrder.getTaxAmount())
                .add(purchaseOrder.getShippingCost());

        purchaseOrder.setSubtotal(subtotal);
        purchaseOrder.setTotalAmount(total);

        purchaseOrderRepository.save(purchaseOrder);
    }

    private void checkOrderEditable(PurchaseOrder purchaseOrder) {
        if (purchaseOrder.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new RuntimeException(
                    "Only DRAFT purchase orders can be modified"
            );
        }
    }

    private PurchaseOrderItem findItem(Integer id) {
        return purchaseOrderItemRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Purchase order item not found"
                        )
                );
    }

    private PurchaseOrder findPurchaseOrder(Integer id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Purchase order not found"
                        )
                );
    }

    private Medicine findMedicine(Integer id) {
        return medicineRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Medicine not found")
                );
    }

    private PurchaseOrderItemResponseDTO mapToResponse(
            PurchaseOrderItem item
    ) {
        PurchaseOrderItemResponseDTO dto =
                new PurchaseOrderItemResponseDTO();

        dto.setId(item.getId());
        dto.setPurchaseOrderId(item.getPurchaseOrder().getId());

        dto.setMedicineId(item.getMedicine().getId());
        dto.setMedicineName(item.getMedicine().getName());

        dto.setQuantity(item.getQuantity());
        dto.setReceivedQuantity(item.getReceivedQuantity());

        dto.setUnitPrice(item.getUnitPrice());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setTaxAmount(item.getTaxAmount());
        dto.setTotalAmount(item.getTotalAmount());

        dto.setExpiryDate(item.getExpiryDate());
        dto.setBatchNumber(item.getBatchNumber());
        dto.setNotes(item.getNotes());

        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }
}
