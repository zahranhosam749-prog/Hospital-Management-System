
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.BedRequestDTO;
import com.test1.hospital_management_system.DTO.BedResponseDTO;
import com.test1.hospital_management_system.Model.Bed;
import com.test1.hospital_management_system.Model.BedStatus;
import com.test1.hospital_management_system.Model.Room;
import com.test1.hospital_management_system.Repo.BedRepository;
import com.test1.hospital_management_system.Repo.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BedService {

    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;

    // Create Bed
    public BedResponseDTO create(BedRequestDTO request) {

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        if (bedRepository.existsByRoomIdAndBedNumber(
                request.getRoomId(),
                request.getBedNumber())) {

            throw new RuntimeException(
                    "Bed Number Already Exists In This Room");
        }

        Bed bed = new Bed();

        bed.setBedNumber(request.getBedNumber());
        bed.setRoom(room);

        if (request.getStatus() == null) {
            bed.setStatus(BedStatus.AVAILABLE);
        } else {
            bed.setStatus(request.getStatus());
        }

        Bed savedBed = bedRepository.save(bed);

        return mapToResponse(savedBed);
    }

    // Get All Beds
    public List<BedResponseDTO> getAll() {

        return bedRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Bed By ID
    public BedResponseDTO getById(Integer id) {

        Bed bed = bedRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bed Not Found"));

        return mapToResponse(bed);
    }

    // Update Bed
    public BedResponseDTO update(Integer id, BedRequestDTO request) {

        Bed bed = bedRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bed Not Found"));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        boolean bedNumberExists =
                bedRepository.existsByRoomIdAndBedNumber(
                        request.getRoomId(),
                        request.getBedNumber()
                );

        if (bedNumberExists &&
                (!bed.getRoom().getId().equals(request.getRoomId()) ||
                        !bed.getBedNumber().equals(request.getBedNumber()))) {

            throw new RuntimeException(
                    "Bed Number Already Exists In This Room");
        }

        bed.setBedNumber(request.getBedNumber());
        bed.setRoom(room);

        if (request.getStatus() != null) {
            bed.setStatus(request.getStatus());
        }

        Bed updatedBed = bedRepository.save(bed);

        return mapToResponse(updatedBed);
    }

    // Delete Bed
    public void delete(Integer id) {

        Bed bed = bedRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bed Not Found"));

        bedRepository.delete(bed);
    }

    // Convert Bed Entity To Response DTO
    private BedResponseDTO mapToResponse(Bed bed) {

        return new BedResponseDTO(
                bed.getId(),
                bed.getBedNumber(),
                bed.getRoom().getId(),
                bed.getStatus()
        );
    }
}
