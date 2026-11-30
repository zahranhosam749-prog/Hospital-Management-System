package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.UserRequestDTO;
import com.test1.hospital_management_system.DTO.UserResponseDTO;
import com.test1.hospital_management_system.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @PostMapping
    public UserResponseDTO create(
            @Valid @RequestBody UserRequestDTO userRequestDTO) {
        return userService.create(userRequestDTO);
    }

    @GetMapping("/{id}")
    public UserResponseDTO getById(@PathVariable Integer id) {
        return userService.getById(id);
    }

    @GetMapping
    public List<UserResponseDTO> getAll() {
        return userService.getAll();
    }

    @PutMapping("/{id}")
    public UserResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO userRequestDTO) {
        return userService.update(id, userRequestDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Integer id) {
        userService.delete(id);
    }
}