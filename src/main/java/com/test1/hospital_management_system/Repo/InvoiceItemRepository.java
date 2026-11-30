
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Integer> {

    List<InvoiceItem> findByInvoiceId(Integer invoiceId);
}
