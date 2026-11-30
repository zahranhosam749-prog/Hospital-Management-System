
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PaymentReceiptRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentReceiptResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class PaymentReceiptService {

    private final PaymentReceiptRepository paymentReceiptRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    // Create Payment Receipt
    public PaymentReceiptResponseDTO create(PaymentReceiptRequestDTO request) {

        // البحث عن عملية الدفع
        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() ->
                        new RuntimeException("Payment Not Found"));

        // التأكد أن عملية الدفع مكتملة
        if (payment.getPaymentStatus() != PaymentStatus.COMPLETED) {
            throw new RuntimeException(
                    "Receipt Can Only Be Issued For Completed Payments");
        }

        // التأكد أنه لم يتم إصدار إيصال لهذه العملية من قبل
        if (paymentReceiptRepository.existsByPaymentId(request.getPaymentId())) {
            throw new RuntimeException(
                    "Receipt Already Exists For This Payment");
        }

        // التأكد من عدم تكرار رقم الإيصال
        if (paymentReceiptRepository.existsByReceiptNumber(
                request.getReceiptNumber())) {

            throw new RuntimeException(
                    "Receipt Number Already Exists");
        }

        // البحث عن المستخدم الذي أصدر الإيصال
        User issuedBy = null;

        if (request.getIssuedBy() != null) {
            issuedBy = userRepository.findById(request.getIssuedBy())
                    .orElseThrow(() ->
                            new RuntimeException("User Not Found"));
        }

        // إنشاء الإيصال
        PaymentReceipt receipt = new PaymentReceipt();

        receipt.setPayment(payment);
        receipt.setReceiptNumber(request.getReceiptNumber());

        // أخذ بيانات الدفع الأصلية من Payment
        receipt.setAmount(payment.getAmount());
        receipt.setCurrency(payment.getCurrency());
        receipt.setPaymentMethod(payment.getPaymentMethod().name());

        receipt.setIssuedBy(issuedBy);
        receipt.setReceiptStatus(PaymentReceiptStatus.ISSUED);
        receipt.setReceiptDate(LocalDateTime.now());
        receipt.setNotes(request.getNotes());

        PaymentReceipt savedReceipt =
                paymentReceiptRepository.save(receipt);

        return mapToResponse(savedReceipt);
    }

    // Cancel Payment Receipt
    public PaymentReceiptResponseDTO cancel(Integer id) {

        PaymentReceipt receipt = findReceipt(id);

        if (receipt.getReceiptStatus() == PaymentReceiptStatus.CANCELLED) {
            throw new RuntimeException(
                    "Payment Receipt Is Already Cancelled");
        }

        receipt.setReceiptStatus(PaymentReceiptStatus.CANCELLED);

        PaymentReceipt updatedReceipt =
                paymentReceiptRepository.save(receipt);

        return mapToResponse(updatedReceipt);
    }

    // Get Payment Receipt By ID
    @Transactional(readOnly = true)
    public PaymentReceiptResponseDTO getById(Integer id) {

        PaymentReceipt receipt = findReceipt(id);

        return mapToResponse(receipt);
    }

    // Get All Payment Receipts
    @Transactional(readOnly = true)
    public List<PaymentReceiptResponseDTO> getAll() {

        return paymentReceiptRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Receipt By Payment ID
    @Transactional(readOnly = true)
    public PaymentReceiptResponseDTO getByPaymentId(Integer paymentId) {

        return paymentReceiptRepository.findByPaymentId(paymentId)
                .map(this::mapToResponse)
                .orElseThrow(() ->
                        new RuntimeException("Payment Receipt Not Found"));
    }

    // Get Receipts By Status
    @Transactional(readOnly = true)
    public List<PaymentReceiptResponseDTO> getByStatus(
            PaymentReceiptStatus status) {

        return paymentReceiptRepository.findByReceiptStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Receipts By User
    @Transactional(readOnly = true)
    public List<PaymentReceiptResponseDTO> getByIssuedBy(Integer userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));

        return paymentReceiptRepository.findByIssuedById(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find Receipt
    private PaymentReceipt findReceipt(Integer id) {

        return paymentReceiptRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment Receipt Not Found"));
    }

    // Convert Entity To Response DTO
    private PaymentReceiptResponseDTO mapToResponse(
            PaymentReceipt receipt) {

        return new PaymentReceiptResponseDTO(
                receipt.getId(),

                receipt.getPayment().getId(),

                receipt.getReceiptNumber(),
                receipt.getReceiptDate(),

                receipt.getAmount(),
                receipt.getCurrency(),
                receipt.getPaymentMethod(),

                receipt.getIssuedBy() != null
                        ? receipt.getIssuedBy().getId() : null,

                receipt.getIssuedBy() != null
                        ? receipt.getIssuedBy().getName() : null,

                receipt.getReceiptStatus(),
                receipt.getNotes(),

                receipt.getCreatedAt(),
                receipt.getUpdatedAt()
        );
    }
}
