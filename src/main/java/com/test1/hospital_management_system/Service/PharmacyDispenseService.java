
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PharmacyDispenseRequestDTO;
import com.test1.hospital_management_system.DTO.PharmacyDispenseResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class PharmacyDispenseService {

    private final PharmacyDispenseRepository pharmacyDispenseRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final PharmacyDispenseItemRepository itemRepository;

    // CREATE DISPENSE
    public PharmacyDispenseResponseDTO createDispense(
            PharmacyDispenseRequestDTO dto) {

        if (dto == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dispense request is required"
            );
        }

        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient not found"
                ));

        Warehouse warehouse = warehouseRepository.findById(dto.getWarehouseId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Warehouse not found"
                ));

        // Get authenticated user from JWT
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user not found"
            );
        }

        User dispensedBy = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user does not exist"
                ));

        Prescription prescription = null;

        if (dto.getPrescriptionId() != null) {

            prescription = prescriptionRepository
                    .findById(dto.getPrescriptionId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Prescription not found"
                    ));

            // Ensure prescription belongs to the selected patient
            if (!Objects.equals(
                    prescription.getPatient().getId(),
                    patient.getId()
            )) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Prescription does not belong to this patient"
                );
            }
        }

        PharmacyDispense dispense = new PharmacyDispense();

        dispense.setPatient(patient);
        dispense.setPrescription(prescription);
        dispense.setWarehouse(warehouse);
        dispense.setDispensedBy(dispensedBy);
        dispense.setNotes(dto.getNotes());
        dispense.setStatus(PharmacyDispenseStatus.PENDING);

        PharmacyDispense savedDispense =
                pharmacyDispenseRepository.save(dispense);

        return mapToResponse(savedDispense);
    }

    // GET DISPENSE BY ID
    @Transactional(readOnly = true)
    public PharmacyDispenseResponseDTO getDispenseById(Integer id) {

        PharmacyDispense dispense = pharmacyDispenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense not found"
                ));

        return mapToResponse(dispense);
    }

    // GET ALL DISPENSES
    @Transactional(readOnly = true)
    public List<PharmacyDispenseResponseDTO> getAllDispenses() {

        return pharmacyDispenseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET DISPENSES BY PATIENT
    @Transactional(readOnly = true)
    public List<PharmacyDispenseResponseDTO> getDispensesByPatient(
            Integer patientId) {

        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Patient not found"
            );
        }

        return pharmacyDispenseRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET DISPENSES BY STATUS
    @Transactional(readOnly = true)
    public List<PharmacyDispenseResponseDTO> getDispensesByStatus(
            PharmacyDispenseStatus status) {

        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dispense status is required"
            );
        }

        return pharmacyDispenseRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // CANCEL DISPENSE
    public PharmacyDispenseResponseDTO updateStatus(
            Integer id,
            PharmacyDispenseStatus status) {

        PharmacyDispense dispense = pharmacyDispenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense not found"
                ));

        // Only cancellation is allowed through this method
        if (status != PharmacyDispenseStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dispense status cannot be changed manually. "
                            + "Dispensing must be completed through the dispense items workflow."
            );
        }

        if (dispense.getStatus() != PharmacyDispenseStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending dispenses can be cancelled"
            );
        }

        // Prevent cancellation if dispense items already exist
        boolean hasItems = !itemRepository
                .findByPharmacyDispenseId(id)
                .isEmpty();

        if (hasItems) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel a dispense that already contains dispensed items"
            );
        }

        dispense.setStatus(PharmacyDispenseStatus.CANCELLED);

        PharmacyDispense updated =
                pharmacyDispenseRepository.save(dispense);

        return mapToResponse(updated);
    }

    // DELETE DISPENSE
    public void deleteDispense(Integer id) {

        PharmacyDispense dispense = pharmacyDispenseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pharmacy dispense not found"
                ));

        if (dispense.getStatus() != PharmacyDispenseStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending dispenses can be deleted"
            );
        }

        boolean hasItems = !itemRepository
                .findByPharmacyDispenseId(id)
                .isEmpty();

        if (hasItems) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot delete a dispense that contains items"
            );
        }

        pharmacyDispenseRepository.delete(dispense);
    }

    // MAP TO RESPONSE DTO
    private PharmacyDispenseResponseDTO mapToResponse(
            PharmacyDispense dispense) {

        PharmacyDispenseResponseDTO dto =
                new PharmacyDispenseResponseDTO();

        dto.setId(dispense.getId());

        dto.setPatientId(dispense.getPatient().getId());
        dto.setPatientName(dispense.getPatient().getName());

        if (dispense.getPrescription() != null) {
            dto.setPrescriptionId(dispense.getPrescription().getId());
        }

        dto.setWarehouseId(dispense.getWarehouse().getId());
        dto.setWarehouseName(dispense.getWarehouse().getName());

        dto.setDispensedById(dispense.getDispensedBy().getId());
        dto.setDispensedByName(
                dispense.getDispensedBy().getEmail()
        );

        dto.setDispenseDate(dispense.getDispenseDate());
        dto.setStatus(dispense.getStatus());
        dto.setNotes(dispense.getNotes());
        dto.setCreatedAt(dispense.getCreatedAt());
        dto.setUpdatedAt(dispense.getUpdatedAt());

        return dto;
    }
}
