
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.InsuranceClaimRequestDTO;
import com.test1.hospital_management_system.DTO.InsuranceClaimResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.InsuranceClaimRepository;
import com.test1.hospital_management_system.Repo.InvoiceRepository;
import com.test1.hospital_management_system.Repo.PatientInsuranceRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class InsuranceClaimService {

    private final InsuranceClaimRepository insuranceClaimRepository;
    private final InvoiceRepository invoiceRepository;
    private final PatientInsuranceRepository patientInsuranceRepository;

    // Create Insurance Claim
    public InsuranceClaimResponseDTO createClaim(InsuranceClaimRequestDTO request) {

        if (insuranceClaimRepository.existsByClaimNumber(request.getClaimNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Claim number already exists!");
        }

        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"));

        PatientInsurance patientInsurance = patientInsuranceRepository
                .findById(request.getPatientInsuranceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient insurance not found!"));

        InsuranceClaim claim = new InsuranceClaim();

        claim.setInvoice(invoice);
        claim.setPatientInsurance(patientInsurance);
        claim.setClaimNumber(request.getClaimNumber());
        claim.setClaimDate(request.getClaimDate());
        claim.setClaimedAmount(
                request.getClaimedAmount() != null
                        ? request.getClaimedAmount() : BigDecimal.ZERO);
        claim.setApprovedAmount(
                request.getApprovedAmount() != null
                        ? request.getApprovedAmount() : BigDecimal.ZERO);
        claim.setRejectedAmount(
                request.getRejectedAmount() != null
                        ? request.getRejectedAmount() : BigDecimal.ZERO);
        claim.setPaidAmount(
                request.getPaidAmount() != null
                        ? request.getPaidAmount() : BigDecimal.ZERO);
        claim.setStatus(
                request.getStatus() != null
                        ? request.getStatus() : InsuranceClaimStatus.DRAFT);
        claim.setRejectionReason(request.getRejectionReason());
        claim.setSubmissionDate(request.getSubmissionDate());
        claim.setApprovalDate(request.getApprovalDate());
        claim.setPaymentDate(request.getPaymentDate());
        claim.setNotes(request.getNotes());

        InsuranceClaim savedClaim = insuranceClaimRepository.save(claim);

        return mapToResponse(savedClaim);
    }

    // Get All Claims
    public List<InsuranceClaimResponseDTO> getAllClaims() {

        return insuranceClaimRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Claim By ID
    public InsuranceClaimResponseDTO getClaimById(Integer id) {

        InsuranceClaim claim = insuranceClaimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Insurance claim not found!"));

        return mapToResponse(claim);
    }

    // Update Claim
    public InsuranceClaimResponseDTO updateClaim(
            Integer id, InsuranceClaimRequestDTO request) {

        InsuranceClaim claim = insuranceClaimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Insurance claim not found!"));

        if (insuranceClaimRepository.existsByClaimNumberAndIdNot(
                request.getClaimNumber(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Claim number already exists!");
        }

        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"));

        PatientInsurance patientInsurance = patientInsuranceRepository
                .findById(request.getPatientInsuranceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient insurance not found!"));

        claim.setInvoice(invoice);
        claim.setPatientInsurance(patientInsurance);
        claim.setClaimNumber(request.getClaimNumber());
        claim.setClaimDate(request.getClaimDate());
        claim.setClaimedAmount(
                request.getClaimedAmount() != null
                        ? request.getClaimedAmount() : BigDecimal.ZERO);
        claim.setApprovedAmount(
                request.getApprovedAmount() != null
                        ? request.getApprovedAmount() : BigDecimal.ZERO);
        claim.setRejectedAmount(
                request.getRejectedAmount() != null
                        ? request.getRejectedAmount() : BigDecimal.ZERO);
        claim.setPaidAmount(
                request.getPaidAmount() != null
                        ? request.getPaidAmount() : BigDecimal.ZERO);
        if (request.getStatus() != null) {
            claim.setStatus(request.getStatus());
        }
        claim.setRejectionReason(request.getRejectionReason());
        claim.setSubmissionDate(request.getSubmissionDate());
        claim.setApprovalDate(request.getApprovalDate());
        claim.setPaymentDate(request.getPaymentDate());
        claim.setNotes(request.getNotes());

        InsuranceClaim updatedClaim = insuranceClaimRepository.save(claim);

        return mapToResponse(updatedClaim);
    }

    // Delete Claim
    public void deleteClaim(Integer id) {

        InsuranceClaim claim = insuranceClaimRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Insurance claim not found!"));

        insuranceClaimRepository.delete(claim);
    }

    // Convert Model To Response DTO
    private InsuranceClaimResponseDTO mapToResponse(InsuranceClaim claim) {

        return new InsuranceClaimResponseDTO(
                claim.getId(),
                claim.getInvoice().getId(),
                claim.getPatientInsurance().getId(),
                claim.getClaimNumber(),
                claim.getClaimDate(),
                claim.getClaimedAmount(),
                claim.getApprovedAmount(),
                claim.getRejectedAmount(),
                claim.getPaidAmount(),
                claim.getStatus(),
                claim.getRejectionReason(),
                claim.getSubmissionDate(),
                claim.getApprovalDate(),
                claim.getPaymentDate(),
                claim.getNotes(),
                claim.getCreatedAt(),
                claim.getUpdatedAt()
        );
    }
}
