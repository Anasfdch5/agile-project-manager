package com.ensa.agile.controller;

import com.ensa.agile.dto.SprintReportDTO;
import com.ensa.agile.service.ReportingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/api/sprints/{sprintId}/report")
    public ResponseEntity<SprintReportDTO> getSprintReport(@PathVariable Long sprintId) {
        return ResponseEntity.ok(reportingService.getSprintReport(sprintId));
    }

    @GetMapping("/api/projects/{projectId}/sprints/history")
    public ResponseEntity<List<SprintReportDTO>> getProjectSprintHistory(@PathVariable Long projectId) {
        List<SprintReportDTO> history = reportingService.getProjectSprintHistory(projectId);
        return history.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(history);
    }
}