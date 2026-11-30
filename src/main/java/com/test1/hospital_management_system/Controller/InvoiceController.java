
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.InvoiceRequestDTO;
import com.test1.hospital_management_system.DTO.InvoiceResponseDTO;
import com.test1.hospital_management_system.Service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InvoiceResponseDTO> createInvoice(
            @Valid @RequestBody InvoiceRequestDTO request) {

        return new ResponseEntity<>(
                invoiceService.createInvoice(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<List<InvoiceResponseDTO>> getAllInvoices() {

        return ResponseEntity.ok(
                invoiceService.getAllInvoices()
        );
    }

    // ADMIN, RECEPTIONIST or DOCTOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'DOCTOR')")
    public ResponseEntity<InvoiceResponseDTO> getInvoiceById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                invoiceService.getInvoiceById(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<InvoiceResponseDTO> updateInvoice(
            @PathVariable Integer id,
            @Valid @RequestBody InvoiceRequestDTO request) {

        return ResponseEntity.ok(
                invoiceService.updateInvoice(id, request)
        );
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInvoice(
            @PathVariable Integer id) {

        invoiceService.deleteInvoice(id);

        return ResponseEntity.noContent().build();
    }
}
