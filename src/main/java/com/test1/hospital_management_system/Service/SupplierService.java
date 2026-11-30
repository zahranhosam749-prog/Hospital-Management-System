package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.SupplierRequestDTO;
import com.test1.hospital_management_system.DTO.SupplierResponseDTO;
import com.test1.hospital_management_system.Model.Supplier;
import com.test1.hospital_management_system.Model.SupplierStatus;
import com.test1.hospital_management_system.Repo.SupplierRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // Create Supplier
    public SupplierResponseDTO createSupplier(SupplierRequestDTO dto) {

        if (supplierRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Supplier name already exists");
        }

        if (dto.getTaxNumber() != null &&
                !dto.getTaxNumber().isBlank() &&
                supplierRepository.existsByTaxNumber(dto.getTaxNumber())) {
            throw new RuntimeException("Tax number already exists");
        }

        Supplier supplier = new Supplier();

        mapToEntity(dto, supplier);

        if (dto.getStatus() == null) {
            supplier.setStatus(SupplierStatus.ACTIVE);
        }

        return mapToResponse(supplierRepository.save(supplier));
    }

    // Update Supplier
    public SupplierResponseDTO updateSupplier(Integer id, SupplierRequestDTO dto) {

        Supplier supplier = findSupplier(id);

        if (supplierRepository.existsByNameAndIdNot(dto.getName(), id)) {
            throw new RuntimeException("Supplier name already exists");
        }

        if (dto.getTaxNumber() != null &&
                !dto.getTaxNumber().isBlank() &&
                supplierRepository.existsByTaxNumberAndIdNot(dto.getTaxNumber(), id)) {
            throw new RuntimeException("Tax number already exists");
        }

        mapToEntity(dto, supplier);

        return mapToResponse(supplierRepository.save(supplier));
    }

    // Get Supplier By ID
    @Transactional(Transactional.TxType.SUPPORTS)
    public SupplierResponseDTO getSupplierById(Integer id) {

        return mapToResponse(findSupplier(id));
    }

    // Get All Suppliers
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<SupplierResponseDTO> getAllSuppliers() {

        return supplierRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Delete Supplier
    public void deleteSupplier(Integer id) {

        Supplier supplier = findSupplier(id);

        supplierRepository.delete(supplier);
    }

    // Find Supplier
    private Supplier findSupplier(Integer id) {

        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Supplier not found with id: " + id));
    }

    // Map DTO To Entity
    private void mapToEntity(SupplierRequestDTO dto, Supplier supplier) {

        supplier.setName(dto.getName());
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setTaxNumber(dto.getTaxNumber());
        supplier.setNotes(dto.getNotes());

        if (dto.getStatus() != null) {
            supplier.setStatus(dto.getStatus());
        }
    }

    // Map Entity To Response DTO
    private SupplierResponseDTO mapToResponse(Supplier supplier) {

        SupplierResponseDTO dto = new SupplierResponseDTO();

        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setContactPerson(supplier.getContactPerson());
        dto.setPhone(supplier.getPhone());
        dto.setEmail(supplier.getEmail());
        dto.setAddress(supplier.getAddress());
        dto.setTaxNumber(supplier.getTaxNumber());
        dto.setStatus(supplier.getStatus());
        dto.setNotes(supplier.getNotes());
        dto.setCreatedAt(supplier.getCreatedAt());
        dto.setUpdatedAt(supplier.getUpdatedAt());

        return dto;
    }
}