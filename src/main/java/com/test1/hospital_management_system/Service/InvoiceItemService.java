
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.InvoiceItemRequestDTO;
import com.test1.hospital_management_system.DTO.InvoiceItemResponseDTO;
import com.test1.hospital_management_system.Model.Invoice;
import com.test1.hospital_management_system.Model.InvoiceItem;
import com.test1.hospital_management_system.Repo.InvoiceItemRepository;
import com.test1.hospital_management_system.Repo.InvoiceRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class InvoiceItemService {

    private final InvoiceItemRepository invoiceItemRepository;
    private final InvoiceRepository invoiceRepository;

    public InvoiceItemResponseDTO createInvoiceItem(InvoiceItemRequestDTO request) {

        if (request.getInvoiceId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invoice ID is required!"
            );
        }

        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"
                ));

        validateRequiredFields(request);

        int quantity = request.getQuantity() == null ? 1 : request.getQuantity();

        BigDecimal discount = request.getDiscountAmount() == null
                ? BigDecimal.ZERO : request.getDiscountAmount();

        BigDecimal tax = request.getTaxAmount() == null
                ? BigDecimal.ZERO : request.getTaxAmount();

        validateAmounts(quantity, request.getUnitPrice(), discount, tax);

        BigDecimal total = calculateTotal(
                quantity, request.getUnitPrice(), discount, tax
        );

        InvoiceItem item = new InvoiceItem();

        item.setInvoice(invoice);
        item.setItemType(request.getItemType());
        item.setDescription(request.getDescription());
        item.setQuantity(quantity);
        item.setUnitPrice(request.getUnitPrice());
        item.setDiscountAmount(discount);
        item.setTaxAmount(tax);
        item.setTotalAmount(total);

        return mapToResponse(invoiceItemRepository.save(item));
    }

    public List<InvoiceItemResponseDTO> getAllInvoiceItems() {

        return invoiceItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InvoiceItemResponseDTO getInvoiceItemById(Integer id) {

        InvoiceItem item = invoiceItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice item not found!"
                ));

        return mapToResponse(item);
    }

    public List<InvoiceItemResponseDTO> getItemsByInvoice(Integer invoiceId) {

        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Invoice not found!"
            );
        }

        return invoiceItemRepository.findByInvoiceId(invoiceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InvoiceItemResponseDTO updateInvoiceItem(
            Integer id,
            InvoiceItemRequestDTO request) {

        InvoiceItem item = invoiceItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice item not found!"
                ));

        if (request.getInvoiceId() != null) {

            Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Invoice not found!"
                    ));

            item.setInvoice(invoice);
        }

        if (request.getItemType() != null) {
            item.setItemType(request.getItemType());
        }

        if (request.getDescription() != null) {
            item.setDescription(request.getDescription());
        }

        if (request.getQuantity() != null) {
            item.setQuantity(request.getQuantity());
        }

        if (request.getUnitPrice() != null) {
            item.setUnitPrice(request.getUnitPrice());
        }

        if (request.getDiscountAmount() != null) {
            item.setDiscountAmount(request.getDiscountAmount());
        }

        if (request.getTaxAmount() != null) {
            item.setTaxAmount(request.getTaxAmount());
        }

        validateRequiredFields(item);

        validateAmounts(
                item.getQuantity(),
                item.getUnitPrice(),
                item.getDiscountAmount(),
                item.getTaxAmount()
        );

        item.setTotalAmount(calculateTotal(
                item.getQuantity(),
                item.getUnitPrice(),
                item.getDiscountAmount(),
                item.getTaxAmount()
        ));

        return mapToResponse(invoiceItemRepository.save(item));
    }

    public void deleteInvoiceItem(Integer id) {

        InvoiceItem item = invoiceItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice item not found!"
                ));

        invoiceItemRepository.delete(item);
    }

    private void validateRequiredFields(InvoiceItemRequestDTO request) {

        if (request.getItemType() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Item type is required!"
            );
        }

        if (request.getDescription() == null
                || request.getDescription().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Description is required!"
            );
        }

        if (request.getUnitPrice() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Unit price is required!"
            );
        }
    }

    private void validateRequiredFields(InvoiceItem item) {

        if (item.getItemType() == null
                || item.getDescription() == null
                || item.getDescription().isBlank()
                || item.getUnitPrice() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item type, description and unit price are required!"
            );
        }
    }

    private void validateAmounts(
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal discount,
            BigDecimal tax) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero!"
            );
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unit price cannot be negative!"
            );
        }

        if (discount == null || discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount amount cannot be negative!"
            );
        }

        if (tax == null || tax.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tax amount cannot be negative!"
            );
        }

        BigDecimal grossAmount = unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );

        if (discount.compareTo(grossAmount) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount cannot exceed the gross amount!"
            );
        }
    }

    private BigDecimal calculateTotal(
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal discount,
            BigDecimal tax) {

        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .subtract(discount)
                .add(tax);
    }

    private InvoiceItemResponseDTO mapToResponse(InvoiceItem item) {

        return new InvoiceItemResponseDTO(
                item.getId(),
                item.getInvoice().getId(),
                item.getItemType(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getDiscountAmount(),
                item.getTaxAmount(),
                item.getTotalAmount(),
                item.getCreatedAt()
        );
    }
}
