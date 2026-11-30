package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.UserRequestDTO;
import com.test1.hospital_management_system.DTO.UserResponseDTO;
import com.test1.hospital_management_system.Model.Role;
import com.test1.hospital_management_system.Model.User;
import com.test1.hospital_management_system.Repo.RoleRepository;
import com.test1.hospital_management_system.Repo.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    public UserResponseDTO create(UserRequestDTO request) {
        Role role = roleRepository.findById(request.getRoleId()).orElseThrow(()->new RuntimeException("Role not found"));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(role);

        User savedUser = userRepository.save(user);
        return new UserResponseDTO(
                (Integer) savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().getName()
        );
    }

    public UserResponseDTO getById(Integer id) {
        User user = userRepository.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        return new UserResponseDTO(
                (Integer) user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().getName()
        );
    }

    public List<UserResponseDTO> getAll() {
        return userRepository.findAll()
                .stream()
                .map(user-> new UserResponseDTO(
                        (Integer)  user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole().getName()
                ))
                .toList();
    }

    public UserResponseDTO update(Integer id, UserRequestDTO request) {
        User user = userRepository.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        user.setName(request.getName());
        Role role = roleRepository.findById(request.getRoleId()).orElseThrow(()->new RuntimeException("Role not found"));
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(role);

        User savedUser = userRepository.save(user);
        return new UserResponseDTO((Integer)
        savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole().getName()
        );

    }

    public void delete(Integer id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
    }

}
