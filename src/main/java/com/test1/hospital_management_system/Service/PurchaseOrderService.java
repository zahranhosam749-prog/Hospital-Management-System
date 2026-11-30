
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PurchaseOrderRequestDTO;
import com.test1.hospital_management_system.DTO.PurchaseOrderResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.PurchaseOrderItemRepository;
import com.test1.hospital_management_system.Repo.PurchaseOrderRepository;
import com.test1.hospital_management_system.Repo.SupplierRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final SupplierRepository supplierRepository;

    public PurchaseOrderService(
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            SupplierRepository supplierRepository
    ) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.supplierRepository = supplierRepository;
    }

    // Create Purchase Order
    public PurchaseOrderResponseDTO createPurchaseOrder(
            PurchaseOrderRequestDTO dto
    ) {

        if (purchaseOrderRepository.existsByOrderNumber(dto.getOrderNumber())) {
            throw new IllegalArgumentException(
                    "Order number already exists");
        }

        Supplier supplier = findSupplier(dto.getSupplierId());

        PurchaseOrder order = new PurchaseOrder();

        order.setSupplier(supplier);
        order.setOrderNumber(dto.getOrderNumber());
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setNotes(dto.getNotes());

        order.setSubtotal(BigDecimal.ZERO);
        order.setDiscountAmount(safeAmount(dto.getDiscountAmount()));
        order.setTaxAmount(safeAmount(dto.getTaxAmount()));
        order.setShippingCost(safeAmount(dto.getShippingCost()));

        order.setStatus(PurchaseOrderStatus.DRAFT);

        calculateTotal(order);

        return mapToResponse(
                purchaseOrderRepository.save(order));
    }

    // Update Purchase Order
    public PurchaseOrderResponseDTO updatePurchaseOrder(
            Integer id,
            PurchaseOrderRequestDTO dto
    ) {

        PurchaseOrder order = findPurchaseOrder(id);

        checkOrderEditable(order);

        if (purchaseOrderRepository.existsByOrderNumberAndIdNot(
                dto.getOrderNumber(), id)) {
            throw new IllegalArgumentException(
                    "Order number already exists");
        }

        Supplier supplier = findSupplier(dto.getSupplierId());

        order.setSupplier(supplier);
        order.setOrderNumber(dto.getOrderNumber());
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setDiscountAmount(safeAmount(dto.getDiscountAmount()));
        order.setTaxAmount(safeAmount(dto.getTaxAmount()));
        order.setShippingCost(safeAmount(dto.getShippingCost()));
        order.setNotes(dto.getNotes());

        // Recalculate subtotal from the actual order items
        calculateSubtotal(order);

        calculateTotal(order);

        return mapToResponse(
                purchaseOrderRepository.save(order));
    }

    // Get Purchase Order By ID
    @Transactional(readOnly = true)
    public PurchaseOrderResponseDTO getPurchaseOrderById(Integer id) {

        return mapToResponse(findPurchaseOrder(id));
    }

    // Get All Purchase Orders
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponseDTO> getAllPurchaseOrders() {

        return purchaseOrderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Purchase Orders By Supplier
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponseDTO> getBySupplierId(
            Integer supplierId
    ) {

        findSupplier(supplierId);

        return purchaseOrderRepository.findBySupplierId(supplierId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Purchase Orders By Status
    @Transactional(readOnly = true)
    public List<PurchaseOrderResponseDTO> getByStatus(
            PurchaseOrderStatus status
    ) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Purchase order status is required");
        }

        return purchaseOrderRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Delete Purchase Order
    public void deletePurchaseOrder(Integer id) {

        PurchaseOrder order = findPurchaseOrder(id);

        checkOrderEditable(order);

        boolean hasItems = !purchaseOrderItemRepository
                .findByPurchaseOrderId(id)
                .isEmpty();

        if (hasItems) {
            throw new IllegalStateException(
                    "Cannot delete purchase order while it contains items. Delete its items first");
        }

        purchaseOrderRepository.delete(order);
    }

    // Calculate Subtotal From Items
    private void calculateSubtotal(PurchaseOrder order) {

        List<PurchaseOrderItem> items =
                purchaseOrderItemRepository
                        .findByPurchaseOrderId(order.getId());

        BigDecimal subtotal = items.stream()
                .map(PurchaseOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setSubtotal(subtotal);
    }
    // Submit Purchase Order
    public PurchaseOrderResponseDTO submitPurchaseOrder(Integer id) {
        PurchaseOrder order = findPurchaseOrder(id);

        if (order.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new RuntimeException(
                    "Only DRAFT purchase orders can be submitted"
            );
        }

        List<PurchaseOrderItem> items =
                purchaseOrderItemRepository.findByPurchaseOrderId(id);

        if (items.isEmpty()) {
            throw new RuntimeException(
                    "Cannot submit a purchase order without items"
            );
        }

        order.setStatus(PurchaseOrderStatus.PENDING);

        return mapToResponse(purchaseOrderRepository.save(order));
    }

    // Approve Purchase Order
    public PurchaseOrderResponseDTO approvePurchaseOrder(Integer id) {
        PurchaseOrder order = findPurchaseOrder(id);

        if (order.getStatus() != PurchaseOrderStatus.PENDING) {
            throw new RuntimeException(
                    "Only PENDING purchase orders can be approved"
            );
        }

        order.setStatus(PurchaseOrderStatus.APPROVED);

        return mapToResponse(purchaseOrderRepository.save(order));
    }

    // Mark Purchase Order As Ordered
    public PurchaseOrderResponseDTO markPurchaseOrderAsOrdered(Integer id) {
        PurchaseOrder order = findPurchaseOrder(id);

        if (order.getStatus() != PurchaseOrderStatus.APPROVED) {
            throw new RuntimeException(
                    "Only APPROVED purchase orders can be marked as ORDERED"
            );
        }

        order.setStatus(PurchaseOrderStatus.ORDERED);

        return mapToResponse(purchaseOrderRepository.save(order));
    }

    // Calculate Total Amount
    private void calculateTotal(PurchaseOrder order) {

        BigDecimal subtotal = safeAmount(order.getSubtotal());
        BigDecimal discount = safeAmount(order.getDiscountAmount());
        BigDecimal tax = safeAmount(order.getTaxAmount());
        BigDecimal shipping = safeAmount(order.getShippingCost());

        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException(
                    "Discount cannot exceed subtotal");
        }

        BigDecimal total = subtotal
                .subtract(discount)
                .add(tax)
                .add(shipping);

        if (total.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Purchase order total cannot be negative");
        }

        order.setTotalAmount(total);
    }

    // Validate Editable Status
    private void checkOrderEditable(PurchaseOrder order) {

        if (order.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new IllegalStateException(
                    "Only DRAFT purchase orders can be modified or deleted");
        }
    }

    // Handle Null Monetary Values
    private BigDecimal safeAmount(BigDecimal amount) {

        if (amount == null) {
            return BigDecimal.ZERO;
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Monetary amounts cannot be negative");
        }

        return amount;
    }

    // Find Purchase Order
    private PurchaseOrder findPurchaseOrder(Integer id) {

        return purchaseOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Purchase Order not found with id: " + id));
    }

    // Find Supplier
    private Supplier findSupplier(Integer supplierId) {

        return supplierRepository.findById(supplierId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Supplier not found with id: " + supplierId));
    }

    // Map Entity To Response DTO
    private PurchaseOrderResponseDTO mapToResponse(
            PurchaseOrder order
    ) {

        PurchaseOrderResponseDTO dto =
                new PurchaseOrderResponseDTO();

        dto.setId(order.getId());
        dto.setSupplierId(order.getSupplier().getId());
        dto.setSupplierName(order.getSupplier().getName());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setOrderDate(order.getOrderDate());
        dto.setExpectedDeliveryDate(order.getExpectedDeliveryDate());
        dto.setSubtotal(order.getSubtotal());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setShippingCost(order.getShippingCost());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setNotes(order.getNotes());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        return dto;
    }
}
