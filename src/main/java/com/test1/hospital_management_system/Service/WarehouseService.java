
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.WarehouseRequestDTO;
import com.test1.hospital_management_system.DTO.WarehouseResponseDTO;
import com.test1.hospital_management_system.Model.User;
import com.test1.hospital_management_system.Model.Warehouse;
import com.test1.hospital_management_system.Model.WarehouseStatus;
import com.test1.hospital_management_system.Repo.UserRepository;
import com.test1.hospital_management_system.Repo.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;

    public WarehouseService(
            WarehouseRepository warehouseRepository,
            UserRepository userRepository
    ) {
        this.warehouseRepository = warehouseRepository;
        this.userRepository = userRepository;
    }

    public WarehouseResponseDTO createWarehouse(WarehouseRequestDTO dto) {

        String name = dto.getName().trim();

        if (warehouseRepository.existsByName(name)) {
            throw new RuntimeException("Warehouse name already exists");
        }

        Warehouse warehouse = new Warehouse();

        warehouse.setName(name);
        warehouse.setLocation(dto.getLocation());
        warehouse.setNotes(dto.getNotes());

        if (dto.getManagerUserId() != null) {
            User manager = userRepository.findById(dto.getManagerUserId())
                    .orElseThrow(() ->
                            new RuntimeException("Manager user not found"));

            warehouse.setManager(manager);
        }

        warehouse.setStatus(
                dto.getStatus() != null
                        ? dto.getStatus()
                        : WarehouseStatus.ACTIVE
        );

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    public WarehouseResponseDTO updateWarehouse(
            Integer id,
            WarehouseRequestDTO dto
    ) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Warehouse not found"));

        String name = dto.getName().trim();

        if (warehouseRepository.existsByNameAndIdNot(name, id)) {
            throw new RuntimeException("Warehouse name already exists");
        }

        warehouse.setName(name);
        warehouse.setLocation(dto.getLocation());
        warehouse.setNotes(dto.getNotes());

        if (dto.getManagerUserId() != null) {
            User manager = userRepository.findById(dto.getManagerUserId())
                    .orElseThrow(() ->
                            new RuntimeException("Manager user not found"));

            warehouse.setManager(manager);
        } else {
            warehouse.setManager(null);
        }

        if (dto.getStatus() != null) {
            warehouse.setStatus(dto.getStatus());
        }

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    @Transactional(readOnly = true)
    public WarehouseResponseDTO getWarehouseById(Integer id) {

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Warehouse not found"));

        return mapToResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponseDTO> getAllWarehouses() {

        return warehouseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public WarehouseResponseDTO updateWarehouseStatus(
            Integer id,
            WarehouseStatus status
    ) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Warehouse not found"));

        if (status == null) {
            throw new RuntimeException("Warehouse status is required");
        }

        warehouse.setStatus(status);

        return mapToResponse(warehouseRepository.save(warehouse));
    }

    private WarehouseResponseDTO mapToResponse(Warehouse warehouse) {

        WarehouseResponseDTO dto = new WarehouseResponseDTO();

        dto.setId(warehouse.getId());
        dto.setName(warehouse.getName());
        dto.setLocation(warehouse.getLocation());
        dto.setStatus(warehouse.getStatus());
        dto.setNotes(warehouse.getNotes());
        dto.setCreatedAt(warehouse.getCreatedAt());
        dto.setUpdatedAt(warehouse.getUpdatedAt());

        if (warehouse.getManager() != null) {
            dto.setManagerUserId(warehouse.getManager().getId());
            dto.setManagerName(warehouse.getManager().getName());
        }

        return dto;
    }
}
