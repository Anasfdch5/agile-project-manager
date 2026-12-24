package com.ensa.agile.service;

import com.ensa.agile.dto.SprintReportDTO;

import java.util.List;

public interface ReportingService {

    SprintReportDTO getSprintReport(Long sprintId);

    List<SprintReportDTO> getProjectSprintHistory(Long projectId);
}
