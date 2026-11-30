
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.LabResultRequestDTO;
import com.test1.hospital_management_system.DTO.LabResultResponseDTO;
import com.test1.hospital_management_system.Model.LabRequestItem;
import com.test1.hospital_management_system.Model.LabResult;
import com.test1.hospital_management_system.Repo.LabRequestItemRepository;
import com.test1.hospital_management_system.Repo.LabResultRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LabResultService {

    private final LabResultRepository labResultRepository;
    private final LabRequestItemRepository labRequestItemRepository;

    public LabResultService(
            LabResultRepository labResultRepository,
            LabRequestItemRepository labRequestItemRepository) {
        this.labResultRepository = labResultRepository;
        this.labRequestItemRepository = labRequestItemRepository;
    }

    // Create
    public LabResultResponseDTO create(LabResultRequestDTO request) {

        LabRequestItem labRequestItem = labRequestItemRepository
                .findById(request.getLabRequestItemId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Request Item Not Found!"));

        LabResult labResult = new LabResult();

        labResult.setLabRequestItem(labRequestItem);
        labResult.setResultValue(request.getResultValue());
        labResult.setReferenceRange(request.getReferenceRange());
        labResult.setResultDate(request.getResultDate());
        labResult.setNotes(request.getNotes());

        return mapToResponse(labResultRepository.save(labResult));
    }

    // Find By ID
    public LabResultResponseDTO findById(Integer id) {

        LabResult labResult = labResultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Result Not Found!"));

        return mapToResponse(labResult);
    }

    // Find All
    public List<LabResultResponseDTO> findAll() {

        return labResultRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find By Lab Request Item ID
    public List<LabResultResponseDTO> findByLabRequestItemId(Integer labRequestItemId) {

        if (!labRequestItemRepository.existsById(labRequestItemId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Lab Request Item Not Found!");
        }

        return labResultRepository.findByLabRequestItemId(labRequestItemId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update
    public LabResultResponseDTO update(Integer id, LabResultRequestDTO request) {

        LabResult labResult = labResultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Result Not Found!"));

        if (request.getLabRequestItemId() != null) {

            LabRequestItem labRequestItem = labRequestItemRepository
                    .findById(request.getLabRequestItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Lab Request Item Not Found!"));

            labResult.setLabRequestItem(labRequestItem);
        }

        if (request.getResultValue() != null) {
            if (request.getResultValue().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Result Value Cannot Be Blank!");
            }
            labResult.setResultValue(request.getResultValue());
        }

        if (request.getReferenceRange() != null) {
            labResult.setReferenceRange(request.getReferenceRange());
        }

        if (request.getResultDate() != null) {
            labResult.setResultDate(request.getResultDate());
        }

        if (request.getNotes() != null) {
            labResult.setNotes(request.getNotes());
        }

        return mapToResponse(labResultRepository.save(labResult));
    }

    // Delete
    public void deleteById(Integer id) {

        LabResult labResult = labResultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab Result Not Found!"));

        labResultRepository.delete(labResult);
    }

    // Convert Entity To Response DTO
    private LabResultResponseDTO mapToResponse(LabResult labResult) {

        return new LabResultResponseDTO(
                labResult.getId(),
                labResult.getLabRequestItem().getId(),
                labResult.getResultValue(),
                labResult.getReferenceRange(),
                labResult.getResultDate(),
                labResult.getNotes()
        );
    }
}
