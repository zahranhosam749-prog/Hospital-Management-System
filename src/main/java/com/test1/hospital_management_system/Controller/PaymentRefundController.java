
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.PaymentRefundRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentRefundResponseDTO;
import com.test1.hospital_management_system.Model.RefundStatus;
import com.test1.hospital_management_system.Service.PaymentRefundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment-refunds")
@RequiredArgsConstructor
public class PaymentRefundController {

    private final PaymentRefundService paymentRefundService;

    // ADMIN or RECEPTIONIST
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentRefundResponseDTO> create(
            @Valid @RequestBody PaymentRefundRequestDTO request) {

        return new ResponseEntity<>(
                paymentRefundService.create(request),
                HttpStatus.CREATED
        );
    }

    // ADMIN only
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentRefundResponseDTO> completeRefund(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentRefundService.completeRefund(id)
        );
    }

    // ADMIN only
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentRefundResponseDTO> cancel(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentRefundService.cancel(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<PaymentRefundResponseDTO> getById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                paymentRefundService.getById(id)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentRefundResponseDTO>> getAll() {

        return ResponseEntity.ok(
                paymentRefundService.getAll()
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentRefundResponseDTO>> getByPaymentId(
            @PathVariable Integer paymentId) {

        return ResponseEntity.ok(
                paymentRefundService.getByPaymentId(paymentId)
        );
    }

    // ADMIN or RECEPTIONIST
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<List<PaymentRefundResponseDTO>> getByStatus(
            @PathVariable RefundStatus status) {

        return ResponseEntity.ok(
                paymentRefundService.getByStatus(status)
        );
    }

    // ADMIN only
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentRefundResponseDTO>> getByProcessedBy(
            @PathVariable Integer userId) {

        return ResponseEntity.ok(
                paymentRefundService.getByProcessedBy(userId)
        );
    }
}
