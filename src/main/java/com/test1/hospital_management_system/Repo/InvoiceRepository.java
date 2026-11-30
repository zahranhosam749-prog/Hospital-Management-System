package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    boolean existsByInvoiceNumber(String invoiceNumber);

    boolean existsByInvoiceNumberAndIdNot(String invoiceNumber, Integer id);

    @Query(value = "SELECT * FROM invoices WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Invoice> findByIdForUpdate(@Param("id") Integer id);
}