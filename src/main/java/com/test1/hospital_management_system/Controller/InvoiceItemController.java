
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.InvoiceItemRequestDTO;
import com.test1.hospital_management_system.DTO.InvoiceItemResponseDTO;
import com.test1.hospital_management_system.Service.InvoiceItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoice-items")
@RequiredArgsConstructor
public class InvoiceItemController {

    private final InvoiceItemService invoiceItemService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InvoiceItemResponseDTO> createInvoiceItem(
            @Valid @RequestBody InvoiceItemRequestDTO request) {

        return new ResponseEntity<>(
                invoiceItemService.createInvoiceItem(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<List<InvoiceItemResponseDTO>> getAllInvoiceItems() {

        return ResponseEntity.ok(
                invoiceItemService.getAllInvoiceItems()
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<InvoiceItemResponseDTO> getInvoiceItemById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                invoiceItemService.getInvoiceItemById(id)
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping("/invoice/{invoiceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<List<InvoiceItemResponseDTO>> getItemsByInvoice(
            @PathVariable Integer invoiceId) {

        return ResponseEntity.ok(
                invoiceItemService.getItemsByInvoice(invoiceId)
        );
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InvoiceItemResponseDTO> updateInvoiceItem(
            @PathVariable Integer id,
            @Valid @RequestBody InvoiceItemRequestDTO request) {

        return ResponseEntity.ok(
                invoiceItemService.updateInvoiceItem(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInvoiceItem(
            @PathVariable Integer id) {

        invoiceItemService.deleteInvoiceItem(id);

        return ResponseEntity.noContent().build();
    }
}
