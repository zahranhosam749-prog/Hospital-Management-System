package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.RadiologyRequestResponseDTO;
import com.test1.hospital_management_system.DTO.RadiologyResultRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyResultResponseDTO;
import com.test1.hospital_management_system.Model.RadiologyRequest;
import com.test1.hospital_management_system.Model.RadiologyRequestItem;
import com.test1.hospital_management_system.Model.RadiologyResult;
import com.test1.hospital_management_system.Repo.RadiologyRequestItemRepository;
import com.test1.hospital_management_system.Repo.RadiologyResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RadiologyResultService {
    private final RadiologyResultRepository radiologyResultRepository;
    private final RadiologyRequestItemRepository radiologyRequestItemRepository;


    public RadiologyResultResponseDTO create(RadiologyResultRequestDTO request) {

        RadiologyRequestItem radiologyRequestItem = radiologyRequestItemRepository
                .findById(request.getRadiologyRequestItemId())
                .orElseThrow(() -> new IllegalArgumentException("Radiology Request Item Not Found"));

        RadiologyResult radiologyResult = new RadiologyResult();

        radiologyResult.setRadiologyRequestItem(radiologyRequestItem);
        radiologyResult.setReport(request.getReport());
        radiologyResult.setImageUrl(request.getImageUrl());
        radiologyResult.setNotes(request.getNotes());

        RadiologyResult savedResult = radiologyResultRepository.save(radiologyResult);

        return new RadiologyResultResponseDTO(
                savedResult.getId(),
                savedResult.getRadiologyRequestItem().getId(),
                savedResult.getReport(),
                savedResult.getImageUrl(),
                savedResult.getResultDate(),
                savedResult.getNotes()
        );
    }
    public RadiologyResultResponseDTO getById(Integer id) {
        RadiologyResult radiologyResult = radiologyResultRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Radiology Result Not Found"));

        return new RadiologyResultResponseDTO(
                radiologyResult.getId(),
                radiologyResult.getRadiologyRequestItem().getId(),
                radiologyResult.getReport(),
                radiologyResult.getImageUrl(),
                radiologyResult.getResultDate(),
                radiologyResult.getNotes()
        );

    }
   public List<RadiologyResultResponseDTO> getAll() {
        return radiologyResultRepository.findAll()
                .stream()
                .map(result -> new RadiologyResultResponseDTO(
                        result.getId(),
                        result.getRadiologyRequestItem().getId(),
                        result.getReport(),
                        result.getImageUrl(),
                        result.getResultDate(),
                        result.getNotes()
                )).toList();
    }
    public RadiologyResultResponseDTO update(Integer id, RadiologyResultRequestDTO request) {
        RadiologyResult radiologyResult = radiologyResultRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Radiology Result Not Found"));

        RadiologyRequestItem radiologyRequestItem = radiologyRequestItemRepository.findById(request.getRadiologyRequestItemId())
                .orElseThrow(() -> new IllegalArgumentException("Radiology Request Item Not Found"));

        radiologyResult.setRadiologyRequestItem(radiologyRequestItem);
        radiologyResult.setReport(request.getReport());
        radiologyResult.setImageUrl(request.getImageUrl());
        radiologyResult.setNotes(request.getNotes());

        RadiologyResult savedResult = radiologyResultRepository.save(radiologyResult);

        return new RadiologyResultResponseDTO(
                savedResult.getId(),
                savedResult.getRadiologyRequestItem().getId(),
                savedResult.getReport(),
                savedResult.getImageUrl(),
                savedResult.getResultDate(),
                savedResult.getNotes()
        );
    }
    public void delete(Integer id) {
        RadiologyResult radiologyResult = radiologyResultRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Radiology Result Not Found"));
        radiologyResultRepository.delete(radiologyResult);
    }



}

