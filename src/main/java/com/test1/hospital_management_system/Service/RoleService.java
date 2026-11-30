package com.test1.hospital_management_system.Service;
import com.test1.hospital_management_system.DTO.RoleRequestDTO;
import com.test1.hospital_management_system.DTO.RoleResponseDTO;
import com.test1.hospital_management_system.Model.Role;
import com.test1.hospital_management_system.Repo.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {
    private final RoleRepository roleRepository;
    public RoleService (RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public RoleResponseDTO create(RoleRequestDTO request) {
        Role role = new Role();
        role.setName(request.getName());
        Role savedRole = roleRepository.save(role);

        return new RoleResponseDTO(
                savedRole.getId(),
                savedRole.getName()
        );
    }

    public RoleResponseDTO getById(Integer id) {
        Role role = roleRepository.findById(id).orElseThrow(()-> new RuntimeException("Role not found"));
        return new RoleResponseDTO(
                role.getId(),
                role.getName()
        );
    }
    public List<RoleResponseDTO> getAll() {
        return roleRepository.findAll().stream().map(role -> new RoleResponseDTO(
                 role.getId(),
                role.getName()
        ))
                .toList();

    }

    public RoleResponseDTO update(Integer id, RoleRequestDTO request) {
        Role role = roleRepository.findById(id).orElseThrow(()-> new RuntimeException("Role not found"));
        role.setName(request.getName());
        Role updatedRole  = roleRepository.save(role);
        return new RoleResponseDTO(
                updatedRole .getId(),
                updatedRole .getName()
        );
    }

    public void delete(Integer id) {
         Role role = roleRepository.findById(id).orElseThrow(()-> new RuntimeException("Role not found"));
         roleRepository.delete(role);
    }


}
