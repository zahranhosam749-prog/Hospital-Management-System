package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.RadiologyTestRequestDTO;
import com.test1.hospital_management_system.DTO.RadiologyTestResponseDTO;
import com.test1.hospital_management_system.Model.RadiologyTest;
import com.test1.hospital_management_system.Repo.RadiologyTestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RadiologyTestService {
    private final RadiologyTestRepository radiologyTestRepository;
    public RadiologyTestService(RadiologyTestRepository radiologyTestRepository) {
        this.radiologyTestRepository = radiologyTestRepository;
    }
    public RadiologyTestResponseDTO create (RadiologyTestRequestDTO request) {
        RadiologyTest radiologyTest = new RadiologyTest();
        radiologyTest.setName(request.getName());
        radiologyTest.setDescription(request.getDescription());
        radiologyTest.setPrice(request.getPrice());

        RadiologyTest savedRadiologyTest = radiologyTestRepository.save(radiologyTest);
        return new  RadiologyTestResponseDTO(
                savedRadiologyTest.getId(),
                savedRadiologyTest.getName(),
                savedRadiologyTest.getDescription(),
                savedRadiologyTest.getPrice()
        );
    }
    public RadiologyTestResponseDTO getById( Integer id) {
        RadiologyTest radiologyTest=radiologyTestRepository.findById(id)
                .orElseThrow(()->new RuntimeException("radiologyTest not found"));
        return new  RadiologyTestResponseDTO(
                radiologyTest.getId(),
                radiologyTest.getName(),
                radiologyTest.getDescription(),
                radiologyTest.getPrice()
        );
    }


    public List<RadiologyTestResponseDTO> getAll() {
        List<RadiologyTest> radiologyTest = radiologyTestRepository.findAll();
        return radiologyTest.stream()
                .map(radiologyTests -> new RadiologyTestResponseDTO(
                        radiologyTests.getId(),
                        radiologyTests.getName(),
                        radiologyTests.getDescription(),
                        radiologyTests.getPrice()
                )).toList();
    }
    public RadiologyTestResponseDTO update( Integer id, RadiologyTestRequestDTO request) {
        RadiologyTest radiologyTest= radiologyTestRepository
                .findById(id).orElseThrow(()->new RuntimeException("radiologyTest not found"));
        radiologyTest.setName(request.getName());
        radiologyTest.setDescription(request.getDescription());
        radiologyTest.setPrice(request.getPrice());

        RadiologyTest updatedRadiologyTest = radiologyTestRepository.save(radiologyTest);
        return new  RadiologyTestResponseDTO(
                updatedRadiologyTest.getId(),
                updatedRadiologyTest.getName(),
                updatedRadiologyTest.getDescription(),
                updatedRadiologyTest.getPrice()
        );
    }
    public void delete( Integer id) {
        RadiologyTest radiologyTest = radiologyTestRepository.findById(id)
                        .orElseThrow(()->new RuntimeException("radiologyTest not found"));
        radiologyTestRepository.delete(radiologyTest);
    }
}
