
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.StockTransferRequestDTO;
import com.test1.hospital_management_system.DTO.StockTransferResponseDTO;
import com.test1.hospital_management_system.DTO.StockTransferItemRequestDTO;
import com.test1.hospital_management_system.DTO.StockTransferItemResponseDTO;
import com.test1.hospital_management_system.DTO.StockTransferReceiptRequestDTO;
import com.test1.hospital_management_system.Service.StockTransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-transfers")
@RequiredArgsConstructor
public class StockTransferController {

    private final StockTransferService stockTransferService;

    // CREATE STOCK TRANSFER
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferResponseDTO> create(
            @Valid @RequestBody StockTransferRequestDTO request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(stockTransferService.create(request));
    }

    // ADD ITEM TO TRANSFER
    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferItemResponseDTO> addItem(
            @Valid @RequestBody StockTransferItemRequestDTO request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(stockTransferService.addItem(request));
    }

    // SUBMIT TRANSFER FOR APPROVAL
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferResponseDTO> submitForApproval(
            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(
                stockTransferService.submitForApproval(id)
        );
    }

    // APPROVE TRANSFER
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockTransferResponseDTO> approve(
            @PathVariable Integer id,
            @RequestParam Integer approvedById
    ) {

        return ResponseEntity.ok(
                stockTransferService.approve(id, approvedById)
        );
    }

    // DISPATCH TRANSFER
    @PostMapping("/{id}/dispatch")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferResponseDTO> dispatch(
            @PathVariable Integer id,
            @RequestParam Integer performedById
    ) {

        return ResponseEntity.ok(
                stockTransferService.dispatch(id, performedById)
        );
    }

    // RECEIVE TRANSFER ITEM
    @PostMapping("/{transferId}/items/{itemId}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferItemResponseDTO> receiveItem(
            @PathVariable Integer transferId,
            @PathVariable Integer itemId,
            @Valid @RequestBody StockTransferReceiptRequestDTO request
    ) {

        return ResponseEntity.ok(
                stockTransferService.receiveItem(
                        transferId,
                        itemId,
                        request
                )
        );
    }

    // CANCEL TRANSFER
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockTransferResponseDTO> cancel(
            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(
                stockTransferService.cancel(id)
        );
    }

    // GET TRANSFER BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<StockTransferResponseDTO> getById(
            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(
                stockTransferService.getById(id)
        );
    }

    // GET ALL TRANSFERS
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockTransferResponseDTO>> getAll() {

        return ResponseEntity.ok(
                stockTransferService.getAll()
        );
    }

    // GET TRANSFER ITEMS
    @GetMapping("/{transferId}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST')")
    public ResponseEntity<List<StockTransferItemResponseDTO>> getItems(
            @PathVariable Integer transferId
    ) {

        return ResponseEntity.ok(
                stockTransferService.getItems(transferId)
        );
    }
}
