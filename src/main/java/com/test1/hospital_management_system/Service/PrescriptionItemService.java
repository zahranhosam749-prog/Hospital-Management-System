
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PrescriptionItemRequestDTO;
import com.test1.hospital_management_system.DTO.PrescriptionItemResponseDTO;

import com.test1.hospital_management_system.Model.Medicine;
import com.test1.hospital_management_system.Model.Prescription;
import com.test1.hospital_management_system.Model.PrescriptionItem;

import com.test1.hospital_management_system.Repo.MedicineRepository;
import com.test1.hospital_management_system.Repo.PrescriptionItemRepository;
import com.test1.hospital_management_system.Repo.PrescriptionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionItemService {

    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    // CREATE
    public PrescriptionItemResponseDTO create(
            PrescriptionItemRequestDTO request
    ) {

        validateQuantity(request.getQuantity());

        Prescription prescription = prescriptionRepository
                .findById(request.getPrescriptionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prescription Not Found"
                ));

        Medicine medicine = medicineRepository
                .findById(request.getMedicineId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        PrescriptionItem prescriptionItem = new PrescriptionItem();

        prescriptionItem.setPrescription(prescription);
        prescriptionItem.setMedicine(medicine);
        prescriptionItem.setDosage(request.getDosage());
        prescriptionItem.setFrequency(request.getFrequency());
        prescriptionItem.setDuration(request.getDuration());
        prescriptionItem.setQuantity(request.getQuantity());

        PrescriptionItem savedPrescriptionItem =
                prescriptionItemRepository.save(prescriptionItem);

        return mapToResponse(savedPrescriptionItem);
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public PrescriptionItemResponseDTO findById(int id) {

        PrescriptionItem prescriptionItem =
                prescriptionItemRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Prescription Item Not Found"
                        ));

        return mapToResponse(prescriptionItem);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<PrescriptionItemResponseDTO> getAll() {

        return prescriptionItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE
    public PrescriptionItemResponseDTO update(
            int id,
            PrescriptionItemRequestDTO request
    ) {

        validateQuantity(request.getQuantity());

        PrescriptionItem prescriptionItem =
                prescriptionItemRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Prescription Item Not Found"
                        ));

        Prescription prescription = prescriptionRepository
                .findById(request.getPrescriptionId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Prescription Not Found"
                ));

        Medicine medicine = medicineRepository
                .findById(request.getMedicineId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine Not Found"
                ));

        prescriptionItem.setPrescription(prescription);
        prescriptionItem.setMedicine(medicine);
        prescriptionItem.setDosage(request.getDosage());
        prescriptionItem.setFrequency(request.getFrequency());
        prescriptionItem.setDuration(request.getDuration());
        prescriptionItem.setQuantity(request.getQuantity());

        PrescriptionItem updatedPrescriptionItem =
                prescriptionItemRepository.save(prescriptionItem);

        return mapToResponse(updatedPrescriptionItem);
    }

    // DELETE
    public void deleteById(int id) {

        PrescriptionItem prescriptionItem =
                prescriptionItemRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Prescription Item Not Found"
                        ));

        prescriptionItemRepository.delete(prescriptionItem);
    }

    // VALIDATE QUANTITY
    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }
    }

    // MAP TO RESPONSE DTO
    private PrescriptionItemResponseDTO mapToResponse(
            PrescriptionItem prescriptionItem
    ) {

        return new PrescriptionItemResponseDTO(
                prescriptionItem.getId(),
                prescriptionItem.getPrescription().getId(),
                prescriptionItem.getMedicine().getId(),
                prescriptionItem.getDosage(),
                prescriptionItem.getFrequency(),
                prescriptionItem.getDuration(),
                prescriptionItem.getQuantity()
        );
    }
}
