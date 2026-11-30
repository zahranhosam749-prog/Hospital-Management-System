
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PaymentRefundRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentRefundResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class PaymentRefundService {

    private final PaymentRefundRepository paymentRefundRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;

    // Create Refund Request
    public PaymentRefundResponseDTO create(
            PaymentRefundRequestDTO request) {

        // البحث عن عملية الدفع مع قفلها
        Payment payment = paymentRepository.findByIdForUpdate(
                request.getPaymentId()
        ).orElseThrow(() ->
                new RuntimeException("Payment Not Found"));

        // التأكد أن عملية الدفع تسمح بالاسترداد
        validatePaymentForRefund(payment);

        // التحقق من مبلغ الاسترداد
        validateRefundAmount(request.getAmount());

        // حساب إجمالي المبالغ التي تم استردادها بالفعل

// حساب إجمالي الاستردادات المكتملة
        BigDecimal completedRefunds =
                paymentRefundRepository.sumRefundsByPaymentIdAndStatus(
                        payment.getId(),
                        RefundStatus.COMPLETED
                );

        BigDecimal pendingRefunds =
                paymentRefundRepository.sumRefundsByPaymentIdAndStatus(
                        payment.getId(),
                        RefundStatus.PENDING
                );

        BigDecimal refundableAmount =
                payment.getAmount()
                        .subtract(completedRefunds)
                        .subtract(pendingRefunds);


        if (request.getAmount().compareTo(refundableAmount) > 0) {
            throw new RuntimeException(
                    "Refund Amount Exceeds Remaining Refundable Amount");
        }

        if (request.getRefundReference() != null
                && !request.getRefundReference().isBlank()
                && paymentRefundRepository.existsByRefundReference(
                request.getRefundReference())) {

            throw new RuntimeException(
                    "Refund Reference Already Exists");
        }

        // التحقق من طريقة الاسترداد
        validateRefundMethod(request);

        // البحث عن المستخدم المسؤول عن الاسترداد
        User processedBy = null;

        if (request.getProcessedBy() != null) {
            processedBy = userRepository.findById(
                    request.getProcessedBy()
            ).orElseThrow(() ->
                    new RuntimeException("User Not Found"));
        }

        // إنشاء طلب الاسترداد
        PaymentRefund refund = new PaymentRefund();

        refund.setPayment(payment);
        refund.setAmount(request.getAmount());

        // استخدام عملة عملية الدفع الأصلية
        refund.setCurrency(payment.getCurrency());

        refund.setRefundMethod(request.getRefundMethod());
        refund.setRefundStatus(RefundStatus.PENDING);
        refund.setRefundDate(LocalDateTime.now());

        refund.setRefundReference(request.getRefundReference());
        refund.setRefundTransactionId(
                request.getRefundTransactionId());

        refund.setRefundReason(request.getRefundReason());

        refund.setPaymentGateway(request.getPaymentGateway());
        refund.setGatewayRefundId(request.getGatewayRefundId());

        refund.setBankName(request.getBankName());
        refund.setBankTransactionId(
                request.getBankTransactionId());

        refund.setProcessedBy(processedBy);
        refund.setNotes(request.getNotes());

        PaymentRefund savedRefund =
                paymentRefundRepository.save(refund);

        return mapToResponse(savedRefund);
    }

    // Complete Refund



    public PaymentRefundResponseDTO completeRefund(Integer refundId) {

        // 1. البحث عن طلب الاسترداد مع قفله
        PaymentRefund refund = paymentRefundRepository.findByIdForUpdate(
                refundId
        ).orElseThrow(() ->
                new RuntimeException("Payment Refund Not Found")
        );

        // 2. التأكد أن الطلب ما زال معلقًا
        if (refund.getRefundStatus() != RefundStatus.PENDING) {
            throw new RuntimeException(
                    "Only Pending Refunds Can Be Completed"
            );
        }

        // 3. قفل عملية الدفع المرتبطة بالاسترداد
        Payment payment = paymentRepository.findByIdForUpdate(
                refund.getPayment().getId()
        ).orElseThrow(() ->
                new RuntimeException("Payment Not Found")
        );

        // 4. التأكد أن عملية الدفع تسمح بالاسترداد
        validatePaymentForRefund(payment);

        // 5. حساب إجمالي الاستردادات المكتملة
        BigDecimal completedRefunds =
                paymentRefundRepository.sumRefundsByPaymentIdAndStatus(
                        payment.getId(),
                        RefundStatus.COMPLETED
                );

        // 6. حساب المبلغ المتبقي القابل للاسترداد
        BigDecimal refundableAmount =
                payment.getAmount().subtract(completedRefunds);

        if (refund.getAmount().compareTo(refundableAmount) > 0) {
            throw new RuntimeException(
                    "Refund Amount Exceeds Remaining Refundable Amount"
            );
        }

        // 7. قفل الفاتورة المرتبطة بعملية الدفع
        Invoice invoice = invoiceRepository.findByIdForUpdate(
                payment.getInvoice().getId()
        ).orElseThrow(() ->
                new RuntimeException("Invoice Not Found")
        );

        // 8. خصم مبلغ الاسترداد من المبلغ المدفوع على الفاتورة
        BigDecimal newPaidAmount =
                invoice.getPaidAmount().subtract(refund.getAmount());

        if (newPaidAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(
                    "Refund Amount Exceeds Invoice Paid Amount"
            );
        }

        // 9. حساب المبلغ المتبقي على الفاتورة
        BigDecimal newRemainingAmount =
                invoice.getTotalAmount().subtract(newPaidAmount);

        if (newRemainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(
                    "Invalid Invoice Remaining Amount"
            );
        }

        invoice.setPaidAmount(newPaidAmount);
        invoice.setRemainingAmount(newRemainingAmount);

        // 10. تحديث حالة الفاتورة
        if (newPaidAmount.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PENDING);
        } else if (newRemainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        // 11. حساب إجمالي المبالغ المستردة بعد العملية الحالية
        BigDecimal totalRefunded =
                completedRefunds.add(refund.getAmount());

        if (totalRefunded.compareTo(payment.getAmount()) == 0) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setPaymentStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }

        // 12. تحديث حالة طلب الاسترداد
        refund.setRefundStatus(RefundStatus.COMPLETED);

        // 13. حفظ التعديلات
        invoiceRepository.save(invoice);
        paymentRepository.save(payment);
        paymentRefundRepository.save(refund);

        // 14. إرجاع النتيجة
        return mapToResponse(refund);
    }



    public PaymentRefundResponseDTO cancel(Integer id) {

        // 1. البحث عن طلب الاسترداد مع قفله
        PaymentRefund refund = paymentRefundRepository.findByIdForUpdate(
                id
        ).orElseThrow(() ->
                new RuntimeException("Payment Refund Not Found")
        );

        // 2. التأكد أن الطلب ما زال معلقًا
        if (refund.getRefundStatus() != RefundStatus.PENDING) {
            throw new RuntimeException(
                    "Only Pending Refunds Can Be Cancelled"
            );
        }

        // 3. قفل عملية الدفع المرتبطة بطلب الاسترداد
        paymentRepository.findByIdForUpdate(
                refund.getPayment().getId()
        ).orElseThrow(() ->
                new RuntimeException("Payment Not Found")
        );

        // 4. إلغاء طلب الاسترداد
        refund.setRefundStatus(RefundStatus.CANCELLED);

        // 5. حفظ التعديل
        PaymentRefund updatedRefund =
                paymentRefundRepository.save(refund);

        // 6. إرجاع النتيجة
        return mapToResponse(updatedRefund);
    }

    // Get Refund By ID
    @Transactional(readOnly = true)
    public PaymentRefundResponseDTO getById(Integer id) {

        PaymentRefund refund = findRefund(id);

        return mapToResponse(refund);
    }

    // Get All Refunds
    @Transactional(readOnly = true)
    public List<PaymentRefundResponseDTO> getAll() {

        return paymentRefundRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // Get Refunds By Payment ID
    @Transactional(readOnly = true)
    public List<PaymentRefundResponseDTO> getByPaymentId(
            Integer paymentId) {

        paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment Not Found"));

        return paymentRefundRepository.findByPaymentId(paymentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Refunds By Status
    @Transactional(readOnly = true)
    public List<PaymentRefundResponseDTO> getByStatus(
            RefundStatus status) {

        return paymentRefundRepository.findByRefundStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Refunds By User
    @Transactional(readOnly = true)
    public List<PaymentRefundResponseDTO> getByProcessedBy(
            Integer userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User Not Found"));

        return paymentRefundRepository.findByProcessedById(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Calculate Completed Refunds
    private BigDecimal calculateCompletedRefunds(Integer paymentId) {

        return paymentRefundRepository.findByPaymentId(paymentId)
                .stream()
                .filter(refund ->
                        refund.getRefundStatus() == RefundStatus.COMPLETED)
                .map(PaymentRefund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Validate Payment
    private void validatePaymentForRefund(Payment payment) {

        if (payment.getPaymentStatus() != PaymentStatus.COMPLETED
                && payment.getPaymentStatus()
                != PaymentStatus.PARTIALLY_REFUNDED) {

            throw new RuntimeException(
                    "Only Completed Or Partially Refunded Payments Can Be Refunded");
        }
    }

    // Validate Refund Amount
    private void validateRefundAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "Refund Amount Must Be Greater Than Zero");
        }
    }

    // Validate Refund Method
    private void validateRefundMethod(
            PaymentRefundRequestDTO request) {

        if (request.getRefundMethod() == null) {
            throw new RuntimeException(
                    "Refund Method Is Required");
        }

        switch (request.getRefundMethod()) {

            case BANK_TRANSFER -> {
                if (request.getBankTransactionId() == null
                        || request.getBankTransactionId().isBlank()) {

                    throw new RuntimeException(
                            "Bank Transaction ID Is Required");
                }
            }

            case ONLINE -> {
                if (request.getPaymentGateway() == null
                        || request.getPaymentGateway().isBlank()) {

                    throw new RuntimeException(
                            "Payment Gateway Is Required");
                }
            }

            default -> {
            }
        }
    }

    // Find Refund
    private PaymentRefund findRefund(Integer id) {

        return paymentRefundRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment Refund Not Found"));
    }

    // Convert Entity To Response DTO
    private PaymentRefundResponseDTO mapToResponse(
            PaymentRefund refund) {

        return new PaymentRefundResponseDTO(
                refund.getId(),
                refund.getPayment().getId(),
                refund.getAmount(),
                refund.getCurrency(),
                refund.getRefundMethod(),
                refund.getRefundStatus(),
                refund.getRefundDate(),
                refund.getRefundReference(),
                refund.getRefundTransactionId(),
                refund.getRefundReason(),
                refund.getPaymentGateway(),
                refund.getGatewayRefundId(),
                refund.getBankName(),
                refund.getBankTransactionId(),
                refund.getProcessedBy() != null
                        ? refund.getProcessedBy().getId() : null,
                refund.getProcessedBy() != null
                        ? refund.getProcessedBy().getName() : null,
                refund.getNotes(),
                refund.getCreatedAt(),
                refund.getUpdatedAt()
        );
    }
}
