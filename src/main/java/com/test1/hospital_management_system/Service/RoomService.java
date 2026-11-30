package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.RoomRequestDTO;
import com.test1.hospital_management_system.DTO.RoomResponseDTO;
import com.test1.hospital_management_system.Model.Department;
import com.test1.hospital_management_system.Model.Room;
import com.test1.hospital_management_system.Repo.DepartmentRepository;
import com.test1.hospital_management_system.Repo.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;
    private final DepartmentRepository departmentRepository;

    public RoomResponseDTO create (RoomRequestDTO request) {

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(()->new RuntimeException("Department Not Found"));

        Room room = new Room();
        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(request.getRoomType());
        room.setDepartment(department);
        room.setStatus(request.getStatus());

        Room roomCreated = roomRepository.save(room);
        return new RoomResponseDTO(
                roomCreated.getId(),
                roomCreated.getRoomNumber(),
                roomCreated.getRoomType(),
                roomCreated.getDepartment().getId(),
                roomCreated.getStatus()
        );

    }
    public RoomResponseDTO getById (int id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Room Not Found"));

        return new RoomResponseDTO(
                room.getId(),
                room.getRoomNumber(),
                room.getRoomType(),
                room.getDepartment().getId(),
                room.getStatus()
        );
    }
    public List<RoomResponseDTO> getAll() {
        return roomRepository.findAll()
                .stream()
                .map(room -> new RoomResponseDTO(
                        room.getId(),
                        room.getRoomNumber(),
                        room.getRoomType(),
                        room.getDepartment().getId(),
                        room.getStatus()
                )).toList();
    }
    public RoomResponseDTO update (Integer id, RoomRequestDTO request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Room Not Found"));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(()->new RuntimeException("Department Not Found"));

        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(request.getRoomType());
        room.setDepartment(department);
        room.setStatus(request.getStatus());

        Room roomUpdated = roomRepository.save(room);
        return new RoomResponseDTO(
                roomUpdated.getId(),
                roomUpdated.getRoomNumber(),
                roomUpdated.getRoomType(),
                roomUpdated.getDepartment().getId(),
                roomUpdated.getStatus()
        );

    }
    public void delete(Integer id) {
        Room room =  roomRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Room Not Found"));
        roomRepository.delete(room);
    }
}
