
package com.test1.hospital_management_system.Repo;

import com.test1.hospital_management_system.Model.StockTransfer;
import com.test1.hospital_management_system.Model.StockTransferStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockTransferRepository
        extends JpaRepository<StockTransfer, Integer> {

    Optional<StockTransfer> findByTransferNumber(String transferNumber);

    boolean existsByTransferNumber(String transferNumber);

    boolean existsByTransferNumberAndIdNot(
            String transferNumber,
            Integer id
    );

    List<StockTransfer> findBySourceWarehouseId(Integer warehouseId);

    List<StockTransfer> findByDestinationWarehouseId(Integer warehouseId);

    List<StockTransfer> findByStatus(StockTransferStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT st FROM StockTransfer st WHERE st.id = :id")
    Optional<StockTransfer> findByIdForUpdate(@Param("id") Integer id);
}
