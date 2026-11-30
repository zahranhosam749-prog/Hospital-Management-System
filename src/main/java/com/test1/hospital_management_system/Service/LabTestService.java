
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.LabTestRequestDTO;
import com.test1.hospital_management_system.DTO.LabTestResponseDTO;
import com.test1.hospital_management_system.Model.LabTest;
import com.test1.hospital_management_system.Repo.LabTestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LabTestService {

    private final LabTestRepository labTestRepository;

    public LabTestService(LabTestRepository labTestRepository) {
        this.labTestRepository = labTestRepository;
    }

    // Create
    public LabTestResponseDTO create(LabTestRequestDTO request) {

        if (labTestRepository.existsByName(request.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Lab Test Name Already Exists!");
        }

        validatePrice(request.getPrice());

        LabTest labTest = new LabTest();

        labTest.setName(request.getName());
        labTest.setDescription(request.getDescription());
        labTest.setPrice(request.getPrice());

        return mapToResponse(labTestRepository.save(labTest));
    }

    // Find By ID
    public LabTestResponseDTO findById(Integer id) {

        LabTest labTest = labTestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Test Not Found!"));

        return mapToResponse(labTest);
    }

    // Find All
    public List<LabTestResponseDTO> findAll() {

        return labTestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update
    public LabTestResponseDTO update(Integer id, LabTestRequestDTO request) {

        LabTest labTest = labTestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Test Not Found!"));

        if (request.getName() != null &&
                !request.getName().equals(labTest.getName())) {

            if (labTestRepository.existsByNameAndIdNot(
                    request.getName(), id)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Lab Test Name Already Exists!");
            }

            labTest.setName(request.getName());
        }

        if (request.getDescription() != null) {
            labTest.setDescription(request.getDescription());
        }

        if (request.getPrice() != null) {
            validatePrice(request.getPrice());
            labTest.setPrice(request.getPrice());
        }

        return mapToResponse(labTestRepository.save(labTest));
    }

    // Delete
    public void deleteById(Integer id) {

        LabTest labTest = labTestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Test Not Found!"));

        labTestRepository.delete(labTest);
    }

    // Validate Price
    private void validatePrice(BigDecimal price) {

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid Lab Test Price!");
        }
    }

    // Convert Entity To Response DTO
    private LabTestResponseDTO mapToResponse(LabTest labTest) {

        return new LabTestResponseDTO(
                labTest.getId(),
                labTest.getName(),
                labTest.getDescription(),
                labTest.getPrice()
        );
    }
}
