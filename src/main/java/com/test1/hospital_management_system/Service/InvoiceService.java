
package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.InvoiceRequestDTO;
import com.test1.hospital_management_system.DTO.InvoiceResponseDTO;
import com.test1.hospital_management_system.Model.Invoice;
import com.test1.hospital_management_system.Model.InvoiceStatus;
import com.test1.hospital_management_system.Model.Patient;
import com.test1.hospital_management_system.Repo.InvoiceRepository;
import com.test1.hospital_management_system.Repo.PatientRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PatientRepository patientRepository;

    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO request) {

        if (request.getPatientId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Patient ID is required!"
            );
        }

        if (request.getInvoiceNumber() == null
                || request.getInvoiceNumber().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invoice number is required!"
            );
        }

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found!"
                ));

        if (invoiceRepository.existsByInvoiceNumber(request.getInvoiceNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Invoice number already exists!"
            );
        }

        Invoice invoice = new Invoice();

        invoice.setPatient(patient);
        invoice.setInvoiceNumber(request.getInvoiceNumber());
        invoice.setInvoiceDate(request.getInvoiceDate());
        invoice.setStatus(
                request.getStatus() == null
                        ? InvoiceStatus.DRAFT
                        : request.getStatus()
        );
        invoice.setDueDate(request.getDueDate());
        invoice.setNotes(request.getNotes());

        invoice.setSubtotal(BigDecimal.ZERO);
        invoice.setDiscountAmount(BigDecimal.ZERO);
        invoice.setTaxAmount(BigDecimal.ZERO);
        invoice.setInsuranceAmount(BigDecimal.ZERO);
        invoice.setTotalAmount(BigDecimal.ZERO);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setRemainingAmount(BigDecimal.ZERO);

        return mapToResponse(invoiceRepository.save(invoice));
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponseDTO> getAllInvoices() {

        return invoiceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponseDTO getInvoiceById(Integer id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"
                ));

        return mapToResponse(invoice);
    }

    public InvoiceResponseDTO updateInvoice(
            Integer id,
            InvoiceRequestDTO request) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"
                ));

        if (request.getPatientId() != null) {

            Patient patient = patientRepository.findById(request.getPatientId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Patient not found!"
                    ));

            invoice.setPatient(patient);
        }

        if (request.getInvoiceNumber() != null
                && !request.getInvoiceNumber().isBlank()) {

            if (invoiceRepository.existsByInvoiceNumberAndIdNot(
                    request.getInvoiceNumber(), id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Invoice number already exists!"
                );
            }

            invoice.setInvoiceNumber(request.getInvoiceNumber());
        }

        if (request.getInvoiceDate() != null) {
            invoice.setInvoiceDate(request.getInvoiceDate());
        }

        if (request.getStatus() != null) {
            invoice.setStatus(request.getStatus());
        }

        if (request.getDueDate() != null) {
            invoice.setDueDate(request.getDueDate());
        }

        if (request.getNotes() != null) {
            invoice.setNotes(request.getNotes());
        }

        return mapToResponse(invoiceRepository.save(invoice));
    }

    public void deleteInvoice(Integer id) {

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found!"
                ));

        invoiceRepository.delete(invoice);
    }

    private InvoiceResponseDTO mapToResponse(Invoice invoice) {

        return new InvoiceResponseDTO(
                invoice.getId(),
                invoice.getPatient().getId(),
                invoice.getPatient().getName(),
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                invoice.getSubtotal(),
                invoice.getDiscountAmount(),
                invoice.getTaxAmount(),
                invoice.getInsuranceAmount(),
                invoice.getTotalAmount(),
                invoice.getPaidAmount(),
                invoice.getRemainingAmount(),
                invoice.getStatus(),
                invoice.getDueDate(),
                invoice.getNotes(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }
}
