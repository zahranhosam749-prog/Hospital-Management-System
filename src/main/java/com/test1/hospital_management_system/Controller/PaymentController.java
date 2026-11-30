
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PaymentRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentResponseDTO;
import com.test1.hospital_management_system.Model.PaymentStatus;
import com.test1.hospital_management_system.Service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentResponseDTO> create(
            @Valid @RequestBody PaymentRequestDTO request) {

        return new ResponseEntity<>(
                paymentService.create(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN or RECEPTIONIST
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentResponseDTO> completePayment(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentService.completePayment(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentService.getById(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentResponseDTO>> getAll() {

        return ResponseEntity.ok(
                paymentService.getAll()
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/invoice/{invoiceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentResponseDTO>> getByInvoiceId(
            @PathVariable Integer invoiceId) {

        return ResponseEntity.ok(
                paymentService.getByInvoiceId(invoiceId)
        );
    }

    // ADMIN only
    @GetMapping("/cashier/{cashierId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentResponseDTO>> getByCashierId(
            @PathVariable Integer cashierId) {

        return ResponseEntity.ok(
                paymentService.getByCashierId(cashierId)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentResponseDTO>> getByStatus(
            @PathVariable PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.getByStatus(status)
        );
    }
}
