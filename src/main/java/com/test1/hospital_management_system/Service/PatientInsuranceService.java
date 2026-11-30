
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.PatientInsuranceRequestDTO;
import com.test1.hospital_management_system.DTO.PatientInsuranceResponseDTO;
import com.test1.hospital_management_system.Model.InsuranceCompany;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Model.PatientInsurance;
import com.test1.hospital_management_system.Repo.InsuranceCompanyRepository;
import com.test1.hospital_management_system.Repo.PatientInsuranceRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class PatientInsuranceService {

    private final PatientInsuranceRepository patientInsuranceRepository;
    private final PatientRepository patientRepository;
    private final InsuranceCompanyRepository insuranceCompanyRepository;

    // Create Patient Insurance
    public PatientInsuranceResponseDTO create(PatientInsuranceRequestDTO request) {

        Patient patient = findPatient(request.getPatientId());

        InsuranceCompany insuranceCompany =
                findInsuranceCompany(request.getInsuranceCompanyId());

        validatePolicyNumber(request.getPolicyNumber(), null);
        validateMemberNumber(request.getMemberNumber(), null);
        validateDates(request.getStartDate(), request.getEndDate());

        PatientInsurance insurance = new PatientInsurance();

        insurance.setPatient(patient);
        insurance.setInsuranceCompany(insuranceCompany);
        insurance.setPolicyNumber(request.getPolicyNumber());
        insurance.setMemberNumber(request.getMemberNumber());
        insurance.setCoveragePercentage(request.getCoveragePercentage());
        insurance.setCoverageLimit(request.getCoverageLimit());
        insurance.setDeductibleAmount(request.getDeductibleAmount());
        insurance.setStartDate(request.getStartDate());
        insurance.setEndDate(request.getEndDate());
        insurance.setStatus(request.getStatus());
        insurance.setNotes(request.getNotes());

        PatientInsurance savedInsurance =
                patientInsuranceRepository.save(insurance);

        return mapToResponse(savedInsurance);
    }

    // Get Patient Insurance By ID
    @Transactional(readOnly = true)
    public PatientInsuranceResponseDTO getById(Integer id) {

        PatientInsurance insurance = findInsurance(id);

        return mapToResponse(insurance);
    }

    // Get All Patient Insurances
    @Transactional(readOnly = true)
    public List<PatientInsuranceResponseDTO> getAll() {

        return patientInsuranceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Patient Insurance
    public PatientInsuranceResponseDTO update(
            Integer id,
            PatientInsuranceRequestDTO request) {

        PatientInsurance insurance = findInsurance(id);

        Patient patient = findPatient(request.getPatientId());

        InsuranceCompany insuranceCompany =
                findInsuranceCompany(request.getInsuranceCompanyId());

        validatePolicyNumber(request.getPolicyNumber(), id);
        validateMemberNumber(request.getMemberNumber(), id);
        validateDates(request.getStartDate(), request.getEndDate());

        insurance.setPatient(patient);
        insurance.setInsuranceCompany(insuranceCompany);
        insurance.setPolicyNumber(request.getPolicyNumber());
        insurance.setMemberNumber(request.getMemberNumber());
        insurance.setCoveragePercentage(request.getCoveragePercentage());
        insurance.setCoverageLimit(request.getCoverageLimit());
        insurance.setDeductibleAmount(request.getDeductibleAmount());
        insurance.setStartDate(request.getStartDate());
        insurance.setEndDate(request.getEndDate());

        if (request.getStatus() != null) {
            insurance.setStatus(request.getStatus());
        }

        insurance.setNotes(request.getNotes());

        PatientInsurance updatedInsurance =
                patientInsuranceRepository.save(insurance);

        return mapToResponse(updatedInsurance);
    }

    // Delete Patient Insurance
    public void delete(Integer id) {

        PatientInsurance insurance = findInsurance(id);

        patientInsuranceRepository.delete(insurance);
    }

    // Find Patient
    private Patient findPatient(Integer patientId) {

        return patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient Not Found"));
    }

    // Find Insurance Company
    private InsuranceCompany findInsuranceCompany(Integer companyId) {

        return insuranceCompanyRepository.findById(companyId)
                .orElseThrow(() ->
                        new RuntimeException("Insurance Company Not Found"));
    }

    // Find Patient Insurance
    private PatientInsurance findInsurance(Integer id) {

        return patientInsuranceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Patient Insurance Not Found"));
    }

    // Validate Policy Number
    private void validatePolicyNumber(String policyNumber, Integer id) {

        boolean exists = (id == null)
                ? patientInsuranceRepository.existsByPolicyNumber(policyNumber)
                : patientInsuranceRepository.existsByPolicyNumberAndIdNot(policyNumber, id);

        if (exists) {
            throw new RuntimeException("Policy Number Already Exists");
        }
    }

    // Validate Member Number
    private void validateMemberNumber(String memberNumber, Integer id) {

        if (memberNumber == null || memberNumber.isBlank()) {
            return;
        }

        boolean exists = (id == null)
                ? patientInsuranceRepository.existsByMemberNumber(memberNumber)
                : patientInsuranceRepository.existsByMemberNumberAndIdNot(memberNumber, id);

        if (exists) {
            throw new RuntimeException("Member Number Already Exists");
        }
    }

    // Validate Insurance Dates
    private void validateDates(LocalDate startDate, LocalDate endDate) {

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new RuntimeException(
                    "End Date Cannot Be Before Start Date");
        }
    }

    // Convert Entity To Response DTO
    private PatientInsuranceResponseDTO mapToResponse(
            PatientInsurance insurance) {

        return new PatientInsuranceResponseDTO(
                insurance.getId(),

                insurance.getPatient().getId(),
                insurance.getPatient().getName(),

                insurance.getInsuranceCompany().getId(),
                insurance.getInsuranceCompany().getName(),

                insurance.getPolicyNumber(),
                insurance.getMemberNumber(),

                insurance.getCoveragePercentage(),
                insurance.getCoverageLimit(),
                insurance.getDeductibleAmount(),

                insurance.getStartDate(),
                insurance.getEndDate(),

                insurance.getStatus(),

                insurance.getNotes(),

                insurance.getCreatedAt(),
                insurance.getUpdatedAt()
        );
    }
}
