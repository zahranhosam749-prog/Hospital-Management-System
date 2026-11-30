package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Integer> {

    boolean existsByName(String name);

    boolean existsByTaxNumber(String taxNumber);

    boolean existsByNameAndIdNot(String name, Integer id);

    boolean existsByTaxNumberAndIdNot(String taxNumber, Integer id);
}