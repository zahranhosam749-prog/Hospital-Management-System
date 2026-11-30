
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.LabRequestItemRequestDTO;
import com.test1.hospital_management_system.DTO.LabRequestItemResponseDTO;
import com.test1.hospital_management_system.Model.LabRequest;
import com.test1.hospital_management_system.Model.LabRequestItem;
import com.test1.hospital_management_system.Model.LabTest;
import com.test1.hospital_management_system.Repo.LabRequestItemRepository;
import com.test1.hospital_management_system.Repo.LabRequestRepository;
import com.test1.hospital_management_system.Repo.LabTestRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class LabRequestItemService {

    private final LabRequestItemRepository labRequestItemRepository;
    private final LabRequestRepository labRequestRepository;
    private final LabTestRepository labTestRepository;

    public LabRequestItemResponseDTO create(
            LabRequestItemRequestDTO request) {

        LabRequest labRequest = labRequestRepository
                .findById(request.getLabRequestId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab request not found!"
                ));

        LabTest labTest = labTestRepository
                .findById(request.getLabTestId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab test not found!"
                ));

        if (labRequestItemRepository.existsByLabRequestIdAndLabTestId(
                request.getLabRequestId(),
                request.getLabTestId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This lab test already exists in this lab request!"
            );
        }

        LabRequestItem labRequestItem = new LabRequestItem();

        labRequestItem.setLabRequest(labRequest);
        labRequestItem.setLabTest(labTest);

        return mapToResponse(
                labRequestItemRepository.save(labRequestItem)
        );
    }

    @Transactional(readOnly = true)
    public LabRequestItemResponseDTO findById(Integer id) {

        LabRequestItem labRequestItem = labRequestItemRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lab request item not found!"
                ));

        return mapToResponse(labRequestItem);
    }

    @Transactional(readOnly = true)
    public List<LabRequestItemResponseDTO> findAll() {

        return labRequestItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LabRequestItemResponseDTO> findByLabRequestId(
            Integer labRequestId) {

        if (!labRequestRepository.existsById(labRequestId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Lab request not found!"
            );
        }

        return labRequestItemRepository
                .findByLabRequestId(labRequestId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LabRequestItemResponseDTO> findByLabTestId(
            Integer labTestId) {

        if (!labTestRepository.existsById(labTestId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Lab test not found!"
            );
        }

        return labRequestItemRepository
                .findByLabTestId(labTestId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public LabRequestItemResponseDTO update(
            Integer id,
            LabRequestItemRequestDTO request) {

        LabRequestItem labRequestItem = labRequestItemRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lab request item not found!"
                ));

        Integer labRequestId = request.getLabRequestId() != null
                ? request.getLabRequestId()
                : labRequestItem.getLabRequest().getId();

        Integer labTestId = request.getLabTestId() != null
                ? request.getLabTestId()
                : labRequestItem.getLabTest().getId();

        LabRequest labRequest = labRequestRepository
                .findById(labRequestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab request not found!"
                ));

        LabTest labTest = labTestRepository
                .findById(labTestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lab test not found!"
                ));

        boolean duplicate = labRequestItemRepository
                .existsByLabRequestIdAndLabTestId(labRequestId, labTestId)
                && (!labRequestItem.getLabRequest().getId().equals(labRequestId)
                || !labRequestItem.getLabTest().getId().equals(labTestId));

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This lab test already exists in this lab request!"
            );
        }

        labRequestItem.setLabRequest(labRequest);
        labRequestItem.setLabTest(labTest);

        return mapToResponse(
                labRequestItemRepository.save(labRequestItem)
        );
    }

    public void deleteById(Integer id) {

        LabRequestItem labRequestItem = labRequestItemRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lab request item not found!"
                ));

        labRequestItemRepository.delete(labRequestItem);
    }

    private LabRequestItemResponseDTO mapToResponse(
            LabRequestItem labRequestItem) {

        return new LabRequestItemResponseDTO(
                labRequestItem.getId(),
                labRequestItem.getLabRequest().getId(),
                labRequestItem.getLabTest().getId()
        );
    }
}
