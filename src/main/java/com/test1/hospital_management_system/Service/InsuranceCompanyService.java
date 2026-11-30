
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.InsuranceCompanyRequestDTO;
import com.test1.hospital_management_system.DTO.InsuranceCompanyResponseDTO;
import com.test1.hospital_management_system.Model.InsuranceCompany;
import com.test1.hospital_management_system.Model.InsuranceCompanyStatus;
import com.test1.hospital_management_system.Repo.InsuranceCompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InsuranceCompanyService {

    private final InsuranceCompanyRepository insuranceCompanyRepository;

    public InsuranceCompanyService(
            InsuranceCompanyRepository insuranceCompanyRepository
    ) {
        this.insuranceCompanyRepository = insuranceCompanyRepository;
    }

    public InsuranceCompanyResponseDTO createInsuranceCompany(
            InsuranceCompanyRequestDTO dto
    ) {
        if (insuranceCompanyRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new RuntimeException(
                    "Insurance company name already exists");
        }

        InsuranceCompany company = new InsuranceCompany();
        company.setName(dto.getName().trim());
        company.setPhone(dto.getPhone());
        company.setEmail(dto.getEmail());
        company.setAddress(dto.getAddress());
        company.setContactPerson(dto.getContactPerson());

        company.setStatus(
                dto.getStatus() != null
                        ? dto.getStatus()
                        : InsuranceCompanyStatus.ACTIVE
        );

        return mapToResponse(
                insuranceCompanyRepository.save(company)
        );
    }

    public InsuranceCompanyResponseDTO updateInsuranceCompany(
            Integer id,
            InsuranceCompanyRequestDTO dto
    ) {
        InsuranceCompany company = insuranceCompanyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Insurance company not found"));

        insuranceCompanyRepository.findByNameIgnoreCase(dto.getName().trim())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new RuntimeException(
                                "Insurance company name already exists");
                    }
                });

        company.setName(dto.getName().trim());
        company.setPhone(dto.getPhone());
        company.setEmail(dto.getEmail());
        company.setAddress(dto.getAddress());
        company.setContactPerson(dto.getContactPerson());

        if (dto.getStatus() != null) {
            company.setStatus(dto.getStatus());
        }

        return mapToResponse(
                insuranceCompanyRepository.save(company)
        );
    }

    @Transactional(readOnly = true)
    public InsuranceCompanyResponseDTO getInsuranceCompanyById(Integer id) {
        InsuranceCompany company = insuranceCompanyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Insurance company not found"));

        return mapToResponse(company);
    }

    @Transactional(readOnly = true)
    public List<InsuranceCompanyResponseDTO> getAllInsuranceCompanies() {
        return insuranceCompanyRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InsuranceCompanyResponseDTO getInsuranceCompanyByName(
            String name
    ) {
        InsuranceCompany company = insuranceCompanyRepository
                .findByNameIgnoreCase(name.trim())
                .orElseThrow(() ->
                        new RuntimeException("Insurance company not found"));

        return mapToResponse(company);
    }

    public InsuranceCompanyResponseDTO updateInsuranceCompanyStatus(
            Integer id,
            InsuranceCompanyStatus status
    ) {
        InsuranceCompany company = insuranceCompanyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Insurance company not found"));

        if (status == null) {
            throw new RuntimeException("Status is required");
        }

        company.setStatus(status);

        return mapToResponse(
                insuranceCompanyRepository.save(company)
        );
    }

    private InsuranceCompanyResponseDTO mapToResponse(
            InsuranceCompany company
    ) {
        InsuranceCompanyResponseDTO dto =
                new InsuranceCompanyResponseDTO();

        dto.setId(company.getId());
        dto.setName(company.getName());
        dto.setPhone(company.getPhone());
        dto.setEmail(company.getEmail());
        dto.setAddress(company.getAddress());
        dto.setContactPerson(company.getContactPerson());
        dto.setStatus(company.getStatus());
        dto.setCreatedAt(company.getCreatedAt());
        dto.setUpdatedAt(company.getUpdatedAt());

        return dto;
    }
}
