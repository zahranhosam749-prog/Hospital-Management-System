package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.RadiologyRequestItemRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyRequestItemResponseDTO;
import com.test1.hospital_management_system.Model.RadiologyRequest;
import com.test1.hospital_management_system.Model.RadiologyRequestItem;
import com.test1.hospital_management_system.Model.RadiologyTest;
import com.test1.hospital_management_system.Repo.RadiologyRequestItemRepository;
import com.test1.hospital_management_system.Repo.RadiologyRequestRepository;
import com.test1.hospital_management_system.Repo.RadiologyTestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RadiologyRequestItemService {
    private final RadiologyRequestItemRepository radiologyRequestItemRepository;
    private final RadiologyRequestRepository radiologyRequestRepository;
    private final RadiologyTestRepository radiologyTestRepository;

    public RadiologyRequestItemResponseDTO create (RadiologyRequestItemRequestDTO request){

        RadiologyRequest radiologyRequest = radiologyRequestRepository.findById(request.getRadiologyRequestId())
                .orElseThrow(()-> new RuntimeException("radiology request not found"));

        RadiologyTest radiologyTest = radiologyTestRepository.findById(request.getRadiologyTestId())
                .orElseThrow(()-> new RuntimeException("radiology test not found"));

        RadiologyRequestItem radiologyRequestItem = new RadiologyRequestItem();

        radiologyRequestItem.setRadiologyRequest(radiologyRequest);
        radiologyRequestItem.setRadiologyTest(radiologyTest);

        RadiologyRequestItem savedItem = radiologyRequestItemRepository.save(radiologyRequestItem);

        return new RadiologyRequestItemResponseDTO(
                savedItem.getId(),
                savedItem.getRadiologyRequest().getId(),
                savedItem.getRadiologyTest().getId()
        );
    }
    public RadiologyRequestItemResponseDTO getById (int id){
        RadiologyRequestItem radiologyRequestItem = radiologyRequestItemRepository .findById(id)
                .orElseThrow(()-> new RuntimeException("radiology request not found"));

        return new RadiologyRequestItemResponseDTO(
                radiologyRequestItem.getId(),
                radiologyRequestItem.getRadiologyRequest().getId(),
                radiologyRequestItem.getRadiologyTest().getId()
        );
    }
    public List<RadiologyRequestItemResponseDTO> getAll(){
        return radiologyRequestItemRepository.findAll()
                .stream()
                .map(item -> new RadiologyRequestItemResponseDTO(
                        item.getId(),
                        item.getRadiologyRequest().getId(),
                        item.getRadiologyTest().getId()
                )).toList();
    }
    public RadiologyRequestItemResponseDTO update(
            int id,
            RadiologyRequestItemRequestDTO request) {

        RadiologyRequestItem radiologyRequestItem = radiologyRequestItemRepository
                .findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Radiology Request Item Not Found"));

        RadiologyRequest radiologyRequest = radiologyRequestRepository
                .findById(request.getRadiologyRequestId())
                .orElseThrow(() -> new IllegalArgumentException("Radiology Request Not Found"));

        RadiologyTest radiologyTest = radiologyTestRepository
                .findById(request.getRadiologyTestId())
                .orElseThrow(() -> new IllegalArgumentException("Radiology Test Not Found"));

        radiologyRequestItem.setRadiologyRequest(radiologyRequest);
        radiologyRequestItem.setRadiologyTest(radiologyTest);

        RadiologyRequestItem updatedItem = radiologyRequestItemRepository.save(radiologyRequestItem);

        return new RadiologyRequestItemResponseDTO(
                updatedItem.getId(),
                updatedItem.getRadiologyRequest().getId(),
                updatedItem.getRadiologyTest().getId()
        );
    }
    public void delete(int id){
        RadiologyRequestItem radiologyRequestItem = radiologyRequestItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Radiology Request Item Not Found"));
        radiologyRequestItemRepository.delete(radiologyRequestItem);
    }

    }


