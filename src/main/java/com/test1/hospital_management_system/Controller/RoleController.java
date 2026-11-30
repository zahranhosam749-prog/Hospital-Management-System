package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RoleRequestDTO;
import com.test1.hospital_management_system.DTO.RoleResponseDTO;
import com.test1.hospital_management_system.Service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // ADMIN فقط
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponseDTO create(
            @Valid @RequestBody RoleRequestDTO roleRequestDTO) {
        return roleService.create(roleRequestDTO);
    }

    // أي مستخدم مسجل دخوله
    @GetMapping("/{id}")
    public RoleResponseDTO getById(@PathVariable Integer id) {
        return roleService.getById(id);
    }

    // أي مستخدم مسجل دخوله
    @GetMapping
    public List<RoleResponseDTO> getAll() {
        return roleService.getAll();
    }

    // ADMIN فقط
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody RoleRequestDTO roleRequestDTO) {
        return roleService.update(id, roleRequestDTO);
    }

    // ADMIN فقط
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteById(@PathVariable Integer id) {
        roleService.delete(id);
    }
}