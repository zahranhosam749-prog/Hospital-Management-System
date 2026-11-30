package com.test1.hospital_management_system.Service;

import com.test1.hospital_management_system.DTO.ReportRequestDTO;
import com.test1.hospital_management_system.DTO.ReportResponseDTO;
import com.test1.hospital_management_system.Model.*;
import com.test1.hospital_management_system.Repo.ReportRepository;
import com.test1.hospital_management_system.Repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public ReportResponseDTO createReport(ReportRequestDTO dto) {

        if (dto.getStartDate() != null
                && dto.getEndDate() != null
                && dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        User generatedBy = userRepository.findById(dto.getGeneratedById())
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));

        Report report = new Report();

        report.setReportName(dto.getReportName());
        report.setReportType(dto.getReportType());
        report.setGeneratedBy(generatedBy);
        report.setStartDate(dto.getStartDate());
        report.setEndDate(dto.getEndDate());
        report.setFilePath(dto.getFilePath());
        report.setFileFormat(dto.getFileFormat());
        report.setNotes(dto.getNotes());
        report.setStatus(ReportStatus.GENERATED);

        return mapToResponse(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public ReportResponseDTO getReportById(Integer id) {

        Report report = reportRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Report not found"));

        return mapToResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> getAllReports() {

        return reportRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> getReportsByType(
            ReportType reportType) {

        return reportRepository.findByReportType(reportType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> getReportsByStatus(
            ReportStatus status) {

        return reportRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReportResponseDTO> getReportsByUser(Integer userId) {

        return reportRepository.findByGeneratedById(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ReportResponseDTO updateReportStatus(
            Integer id, ReportStatus status) {

        Report report = reportRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Report not found"));

        report.setStatus(status);

        return mapToResponse(reportRepository.save(report));
    }

    public void deleteReport(Integer id) {

        Report report = reportRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Report not found"));

        report.setStatus(ReportStatus.DELETED);

        reportRepository.save(report);
    }

    private ReportResponseDTO mapToResponse(Report report) {

        ReportResponseDTO dto = new ReportResponseDTO();

        dto.setId(report.getId());
        dto.setReportName(report.getReportName());
        dto.setReportType(report.getReportType());

        dto.setGeneratedById(report.getGeneratedBy().getId());

        // عرض اسم المستخدم الذي أنشأ التقرير
        dto.setGeneratedByName(
                report.getGeneratedBy().getEmail()
        );

        dto.setGeneratedAt(report.getGeneratedAt());
        dto.setStartDate(report.getStartDate());
        dto.setEndDate(report.getEndDate());
        dto.setFilePath(report.getFilePath());
        dto.setFileFormat(report.getFileFormat());
        dto.setStatus(report.getStatus());
        dto.setNotes(report.getNotes());

        return dto;
    }
}