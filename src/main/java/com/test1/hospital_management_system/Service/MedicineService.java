
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.MedicineRequestDTO;
import com.test1.hospital_management_system.DTO.MedicineResponseDTO;
import com.test1.hospital_management_system.Model.Medicine;
import com.test1.hospital_management_system.Repo.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public MedicineResponseDTO create(MedicineRequestDTO request) {

        if (medicineRepository.existsByName(request.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Medicine name already exists"
            );
        }

        Medicine medicine = new Medicine();
        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setPrice(request.getPrice());

        Medicine savedMedicine = medicineRepository.save(medicine);

        return mapToResponse(savedMedicine);
    }

    public MedicineResponseDTO getById(Integer id) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        return mapToResponse(medicine);
    }

    public List<MedicineResponseDTO> getAll() {

        return medicineRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MedicineResponseDTO update(Integer id, MedicineRequestDTO request) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        if (medicineRepository.existsByNameAndIdNot(
                request.getName(), id
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Medicine name already exists"
            );
        }

        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setPrice(request.getPrice());

        Medicine updatedMedicine = medicineRepository.save(medicine);

        return mapToResponse(updatedMedicine);
    }

    public void delete(Integer id) {

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        medicineRepository.delete(medicine);
    }

    private MedicineResponseDTO mapToResponse(Medicine medicine) {

        return new MedicineResponseDTO(
                medicine.getId(),
                medicine.getName(),
                medicine.getDescription(),
                medicine.getPrice()
        );
    }
}
