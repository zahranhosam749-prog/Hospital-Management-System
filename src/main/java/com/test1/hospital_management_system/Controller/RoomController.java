package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.RoomRequestDTO;
import com.test1.hospital_management_system.DTO.RoomResponseDTO;
import com.test1.hospital_management_system.Service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    // ADMIN only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponseDTO> create(
            @Valid @RequestBody RoomRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(roomService.create(request));
    }

    // Any authenticated user
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> getById(
            @PathVariable Integer id) {
        return ResponseEntity.ok(roomService.getById(id));
    }

    // Any authenticated user
    @GetMapping
    public ResponseEntity<List<RoomResponseDTO>> getAll() {
        return ResponseEntity.ok(roomService.getAll());
    }

    // ADMIN only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody RoomRequestDTO request) {
        return ResponseEntity.ok(roomService.update(id, request));
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}