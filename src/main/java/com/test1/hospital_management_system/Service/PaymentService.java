
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PaymentRequestDTO;
import com.test1.hospital_management_system.DTO.PaymentResponseDTO;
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
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;


    public PaymentResponseDTO create(PaymentRequestDTO request) {

        // قفل الفاتورة لمنع تعارض عمليات الدفع المتزامنة
        Invoice invoice = invoiceRepository.findByIdForUpdate(
                        request.getInvoiceId())
                .orElseThrow(() ->
                        new RuntimeException("Invoice Not Found"));

        validatePaymentAmount(request.getAmount());
        validatePaymentMethod(request);
        validateInvoiceCanReceivePayment(invoice);

        // حساب إجمالي الدفعات المعلقة على الفاتورة
        BigDecimal pendingPayments =
                paymentRepository.sumPaymentsByInvoiceIdAndStatus(
                        invoice.getId(),
                        PaymentStatus.PENDING
                );

        // حساب المبلغ المتاح بعد خصم الدفعات المعلقة
        BigDecimal availableAmount =
                invoice.getRemainingAmount().subtract(pendingPayments);

        if (request.getAmount().compareTo(availableAmount) > 0) {
            throw new RuntimeException(
                    "Payment Amount Exceeds Available Invoice Amount"
            );
        }

        validateReferenceNumber(request.getReferenceNumber(), null);
        validateReceiptNumber(request.getReceiptNumber(), null);

        User cashier = null;

        if (request.getCashierUserId() != null) {
            cashier = userRepository.findById(request.getCashierUserId())
                    .orElseThrow(() ->
                            new RuntimeException("Cashier User Not Found"));
        }

        Payment payment = new Payment();

        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());

        payment.setCurrency(request.getCurrency() == null
                || request.getCurrency().isBlank()
                ? "EGP" : request.getCurrency());

        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(LocalDateTime.now());

        payment.setReferenceNumber(request.getReferenceNumber());
        payment.setTransactionId(request.getTransactionId());
        payment.setAuthorizationCode(request.getAuthorizationCode());
        payment.setPaymentGateway(request.getPaymentGateway());
        payment.setGatewayTransactionId(request.getGatewayTransactionId());
        payment.setGatewayResponse(request.getGatewayResponse());
        payment.setBankName(request.getBankName());
        payment.setBankTransactionId(request.getBankTransactionId());
        payment.setCardType(request.getCardType());
        payment.setCardLastFour(request.getCardLastFour());
        payment.setCashier(cashier);
        payment.setReceiptNumber(request.getReceiptNumber());
        payment.setNotes(request.getNotes());

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }



    public PaymentResponseDTO completePayment(Integer paymentId) {

        // قفل عملية الدفع
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment Not Found"));

        // منع تأكيد نفس الدفعة أكثر من مرة
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Only PENDING payments can be completed");
        }

        // قفل الفاتورة المرتبطة بالدفع
        Invoice invoice = invoiceRepository.findByIdForUpdate(
                        payment.getInvoice().getId())
                .orElseThrow(() ->
                        new RuntimeException("Invoice Not Found"));

        // التأكد أن الفاتورة تقبل الدفع
        validateInvoiceCanReceivePayment(invoice);

        // التأكد أن مبلغ الدفعة لا يتجاوز المتبقي حاليًا
        if (payment.getAmount().compareTo(invoice.getRemainingAmount()) > 0) {
            throw new RuntimeException(
                    "Payment Amount Exceeds Invoice Remaining Amount");
        }

        // حساب إجمالي المبلغ المدفوع بعد الدفعة الحالية
        BigDecimal newPaidAmount =
                invoice.getPaidAmount().add(payment.getAmount());

        // حماية إضافية لمنع تجاوز إجمالي الفاتورة
        if (newPaidAmount.compareTo(invoice.getTotalAmount()) > 0) {
            throw new RuntimeException(
                    "Payment Amount Exceeds Invoice Total Amount");
        }

        // حساب المتبقي الجديد
        BigDecimal remainingAmount =
                invoice.getTotalAmount().subtract(newPaidAmount);

        invoice.setPaidAmount(newPaidAmount);
        invoice.setRemainingAmount(remainingAmount);

        // تحديث حالة الفاتورة
        if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        // تأكيد عملية الدفع
        payment.setPaymentStatus(PaymentStatus.COMPLETED);

        invoiceRepository.save(invoice);
        Payment updatedPayment = paymentRepository.save(payment);

        return mapToResponse(updatedPayment);
    }


    // Get Payment By ID
    @Transactional(readOnly = true)
    public PaymentResponseDTO getById(Integer id) {

        Payment payment = findPayment(id);

        return mapToResponse(payment);
    }

    // Get All Payments
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getAll() {

        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Payments By Invoice
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getByInvoiceId(Integer invoiceId) {

        findInvoice(invoiceId);

        return paymentRepository.findByInvoiceId(invoiceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Payments By Cashier
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getByCashierId(Integer cashierId) {

        userRepository.findById(cashierId)
                .orElseThrow(() ->
                        new RuntimeException("Cashier User Not Found"));

        return paymentRepository.findByCashierId(cashierId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Payments By Status
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getByStatus(PaymentStatus status) {

        return paymentRepository.findByPaymentStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find Invoice
    private Invoice findInvoice(Integer invoiceId) {

        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new RuntimeException("Invoice Not Found"));
    }

    // Find Payment
    private Payment findPayment(Integer paymentId) {

        return paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment Not Found"));
    }

    // Validate Amount
    private void validatePaymentAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Payment Amount Must Be Greater Than Zero");
        }
    }

    // Validate Invoice
    private void validateInvoiceCanReceivePayment(Invoice invoice) {

        if (invoice.getStatus() == InvoiceStatus.DRAFT
                || invoice.getStatus() == InvoiceStatus.CANCELLED
                || invoice.getStatus() == InvoiceStatus.PAID
                || invoice.getStatus() == InvoiceStatus.REFUNDED) {

            throw new RuntimeException(
                    "Invoice Cannot Receive Payments");
        }

        if (invoice.getRemainingAmount() == null
                || invoice.getRemainingAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "Invoice Has No Remaining Amount");
        }
    }

    // Validate Payment Method
    private void validatePaymentMethod(PaymentRequestDTO request) {

        if (request.getPaymentMethod() == null) {
            throw new RuntimeException("Payment Method Is Required");
        }

        if (request.getPaymentMethod() == PaymentMethod.CARD
                && (request.getCardLastFour() == null
                || request.getCardLastFour().isBlank())) {

            throw new RuntimeException(
                    "Card Last Four Digits Are Required");
        }

        if (request.getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                && (request.getBankTransactionId() == null
                || request.getBankTransactionId().isBlank())) {

            throw new RuntimeException(
                    "Bank Transaction ID Is Required");
        }

        if (request.getPaymentMethod() == PaymentMethod.ONLINE
                && (request.getPaymentGateway() == null
                || request.getPaymentGateway().isBlank())) {

            throw new RuntimeException(
                    "Payment Gateway Is Required");
        }
    }

    // Validate Reference Number
    private void validateReferenceNumber(String referenceNumber, Integer id) {

        if (referenceNumber == null || referenceNumber.isBlank()) {
            return;
        }

        boolean exists = (id == null)
                ? paymentRepository.existsByReferenceNumber(referenceNumber)
                : paymentRepository.existsByReferenceNumberAndIdNot(referenceNumber, id);

        if (exists) {
            throw new RuntimeException(
                    "Reference Number Already Exists");
        }
    }

    // Validate Receipt Number
    private void validateReceiptNumber(String receiptNumber, Integer id) {

        if (receiptNumber == null || receiptNumber.isBlank()) {
            return;
        }

        boolean exists = (id == null)
                ? paymentRepository.existsByReceiptNumber(receiptNumber)
                : paymentRepository.existsByReceiptNumberAndIdNot(receiptNumber, id);

        if (exists) {
            throw new RuntimeException(
                    "Receipt Number Already Exists");
        }
    }

    // Convert Entity To Response DTO
    private PaymentResponseDTO mapToResponse(Payment payment) {

        return new PaymentResponseDTO(
                payment.getId(),

                payment.getInvoice().getId(),

                payment.getAmount(),
                payment.getCurrency(),

                payment.getPaymentMethod(),
                payment.getPaymentStatus(),

                payment.getPaymentDate(),

                payment.getReferenceNumber(),
                payment.getTransactionId(),
                payment.getAuthorizationCode(),

                payment.getPaymentGateway(),
                payment.getGatewayTransactionId(),
                payment.getGatewayResponse(),

                payment.getBankName(),
                payment.getBankTransactionId(),

                payment.getCardType(),
                payment.getCardLastFour(),

                payment.getCashier() != null
                        ? payment.getCashier().getId() : null,

                payment.getCashier() != null
                        ? payment.getCashier().getName() : null,

                payment.getReceiptNumber(),
                payment.getNotes(),

                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
