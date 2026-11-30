
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PaymentReceiptRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentReceiptResponseDTO;
import com.test1.hospital_management_system.Model.PaymentReceiptStatus;
import com.test1.hospital_management_system.Service.PaymentReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment-receipts")
@RequiredArgsConstructor
public class PaymentReceiptController {

    private final PaymentReceiptService paymentReceiptService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentReceiptResponseDTO> create(
            @Valid @RequestBody PaymentReceiptRequestDTO request) {

        return new ResponseEntity<>(
                paymentReceiptService.create(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN only
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentReceiptResponseDTO> cancel(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentReceiptService.cancel(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentReceiptResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentReceiptService.getById(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentReceiptResponseDTO>> getAll() {

        return ResponseEntity.ok(
                paymentReceiptService.getAll()
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentReceiptResponseDTO> getByPaymentId(
            @PathVariable Integer paymentId) {

        return ResponseEntity.ok(
                paymentReceiptService.getByPaymentId(paymentId)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentReceiptResponseDTO>> getByStatus(
            @PathVariable PaymentReceiptStatus status) {

        return ResponseEntity.ok(
                paymentReceiptService.getByStatus(status)
        );
    }

    // ADMIN only
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentReceiptResponseDTO>> getByIssuedBy(
            @PathVariable Integer userId) {

        return ResponseEntity.ok(
                paymentReceiptService.getByIssuedBy(userId)
        );
    }
}
