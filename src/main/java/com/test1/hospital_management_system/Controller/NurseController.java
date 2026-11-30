package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.NurseRequestDTO;
import com.test1.hospital_management_system.DTO.NurseResponseDTO;
import com.test1.hospital_management_system.Service.NurseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/nurses")
@RequiredArgsConstructor
public class NurseController {

    private final NurseService nurseService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public NurseResponseDTO create(
            @Valid @RequestBody NurseRequestDTO request) {
        return nurseService.create(request);
    }

    // Any authenticated user
    @GetMapping("/{id}")
    public NurseResponseDTO getById(@PathVariable Integer id) {
        return nurseService.getById(id);
    }

    // Any authenticated user
    @GetMapping
    public List<NurseResponseDTO> getAll() {
        return nurseService.getAll();
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public NurseResponseDTO update(
            @PathVariable Integer id,
            @Valid @RequestBody NurseRequestDTO request) {
        return nurseService.update(id, request);
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        nurseService.delete(id);
    }
}