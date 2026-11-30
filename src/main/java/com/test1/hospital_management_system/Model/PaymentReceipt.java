
package com.test1.hospital_management_system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "payment_receipts")
public class PaymentReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // كل Payment له Receipt واحد فقط
    @OneToOne
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private Payment payment;

    @Column(name = "receipt_number", nullable = false, unique = true, length = 100)
    private String receiptNumber;

    @Column(name = "receipt_date", nullable = false)
    private LocalDateTime receiptDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String currency = "EGP";

    @Column(name = "payment_method", nullable = false, length = 50)
    private String paymentMethod;

    // المستخدم الذي أصدر الإيصال (اختياري)
    @ManyToOne
    @JoinColumn(name = "issued_by")
    private User issuedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "receipt_status", nullable = false)
    private PaymentReceiptStatus receiptStatus = PaymentReceiptStatus.ISSUED;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        if (currency == null) {
            currency = "EGP";
        }

        if (receiptStatus == null) {
            receiptStatus = PaymentReceiptStatus.ISSUED;
        }

        if (receiptDate == null) {
            receiptDate = LocalDateTime.now();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
