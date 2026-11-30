package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.PurchaseOrder;
import com.test1.hospital_management_system.Model.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository
        extends JpaRepository<PurchaseOrder, Integer> {

    boolean existsByOrderNumber(String orderNumber);

    boolean existsByOrderNumberAndIdNot(
            String orderNumber,
            Integer id
    );

    List<PurchaseOrder> findBySupplierId(Integer supplierId);

    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);
}