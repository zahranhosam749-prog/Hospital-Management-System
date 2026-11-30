
package com.test1.hospital_management_system.Controller;

import com.test1.hospital_management_system.DTO.ReportRequestDTO;
import com.test1.hospital_management_system.DTO.ReportResponseDTO;
import com.test1.hospital_management_system.Model.ReportStatus;
import com.test1.hospital_management_system.Model.ReportType;
import com.test1.hospital_management_system.Service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<ReportResponseDTO> createReport(
            @Valid @RequestBody ReportRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.createReport(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportResponseDTO> getReportById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(reportService.getReportById(id));
    }

    @GetMapping
    public ResponseEntity<List<ReportResponseDTO>> getAllReports() {

        return ResponseEntity.ok(reportService.getAllReports());
    }

    @GetMapping("/type/{reportType}")
    public ResponseEntity<List<ReportResponseDTO>> getReportsByType(
            @PathVariable ReportType reportType) {

        return ResponseEntity.ok(
                reportService.getReportsByType(reportType)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReportResponseDTO>> getReportsByStatus(
            @PathVariable ReportStatus status) {

        return ResponseEntity.ok(
                reportService.getReportsByStatus(status)
        );
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReportResponseDTO>> getReportsByUser(
            @PathVariable Integer userId) {

        return ResponseEntity.ok(
                reportService.getReportsByUser(userId)
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ReportResponseDTO> updateReportStatus(
            @PathVariable Integer id,
            @RequestParam ReportStatus status) {

        return ResponseEntity.ok(
                reportService.updateReportStatus(id, status)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Integer id) {

        reportService.deleteReport(id);

        return ResponseEntity.noContent().build();
    }
}
